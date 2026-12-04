/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alipay.sofa.rpc.server.triple;

import com.alipay.sofa.rpc.common.RpcConstants;
import com.alipay.sofa.rpc.common.cache.ReflectCache;
import com.alipay.sofa.rpc.common.utils.StringUtils;
import com.alipay.sofa.rpc.config.ConfigUniqueNameGenerator;
import com.alipay.sofa.rpc.config.ProviderConfig;
import com.alipay.sofa.rpc.context.RpcInvokeContext;
import com.alipay.sofa.rpc.core.exception.RpcErrorType;
import com.alipay.sofa.rpc.core.exception.SofaRpcException;
import com.alipay.sofa.rpc.core.request.SofaRequest;
import com.alipay.sofa.rpc.core.response.SofaResponse;
import com.alipay.sofa.rpc.invoke.Invoker;
import com.alipay.sofa.rpc.server.ProviderProxyInvoker;
import com.alipay.sofa.rpc.transport.SofaStreamObserver;
import triple.Request;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * 为 Triple 的泛化服务、消息转换、错误映射或接口标识分派提供支持。
 * 具体处理见{@link #findInvoker}、{@link #invoke}。
 *
 * unique id invoker
 *
 * @author huicha
 * @version : UniqueIdInvoker.java 2020/12/24
 */
public class UniqueIdInvoker implements Invoker {

    private ReadWriteLock        rwLock;

    private Lock                 readLock;

    private Lock                 writeLook;

    private Map<String, Invoker> uniqueIdInvokerMap;

    /**
     * 构造时以 {@code new ReentrantReadWriteLock()} 初始化 {@code rwLock}。
     */
    public UniqueIdInvoker() {
        this.rwLock = new ReentrantReadWriteLock();
        this.readLock = this.rwLock.readLock();
        this.writeLook = this.rwLock.writeLock();
        this.uniqueIdInvokerMap = new HashMap<>();
    }

    /**
     * 通过{@code this.uniqueIdInvokerMap.putIfAbsent} 仅在键尚未登记时写入。
     *
     * register invoker with unique id from provider config
     *
     * @param providerConfig provider config
     * @param invoker        invoker
     * @return register success or not
     */
    public boolean registerInvoker(ProviderConfig providerConfig, Invoker invoker) {
        this.writeLook.lock();
        try {
            String uniqueId = this.getUniqueId(providerConfig);
            return this.uniqueIdInvokerMap.putIfAbsent(uniqueId, invoker) == null;
        } finally {
            this.writeLook.unlock();
        }
    }

    /**
     * 通过{@code this.uniqueIdInvokerMap.remove} 移除相应条目。
     *
     * unregister invoker with unique id from provider config
     *
     * @param providerConfig provider config
     * @return unregister success or not
     */
    public boolean unRegisterInvoker(ProviderConfig providerConfig) {
        this.writeLook.lock();
        try {
            String uniqueId = this.getUniqueId(providerConfig);
            return this.uniqueIdInvokerMap.remove(uniqueId) != null;
        } finally {
            this.writeLook.unlock();
        }
    }

    /**
     * returns is there any invoker has registed into this invoker
     */
    public boolean hasInvoker() {
        this.readLock.lock();
        try {
            return !this.uniqueIdInvokerMap.isEmpty();
        } finally {
            this.readLock.unlock();
        }
    }

    /**
     * 返回区分同接口服务实例分组的标识。
     *
     * get unique id from provider config, this function won't return null
     *
     * @param providerConfig provider config
     * @return unique id in provider config
     */
    private String getUniqueId(ProviderConfig providerConfig) {
        String uniqueId = providerConfig.getUniqueId();
        return null == uniqueId ? "" : uniqueId;
    }

    /**
     * get unique id from rpc invoke context
     *
     * @return unique id from rpc invoke context
     */
    private String getUniqueIdFromInvokeContext() {
        String uniqueId = (String) RpcInvokeContext.getContext().get(TripleContants.SOFA_UNIQUE_ID);
        return uniqueId == null ? "" : uniqueId;
    }

    /**
     * 将处理交给{@link #findInvoker}。
     *
     * @param request 待处理的请求
     * @return 携带业务结果或错误信息的 RPC 响应
     * @throws SofaRpcException RPC 调用或框架处理失败
     * @see com.alipay.sofa.rpc.invoke.Invoker#invoke
     */
    @Override
    public SofaResponse invoke(SofaRequest request) throws SofaRpcException {
        // find invoker and invoke
        String interfaceName = request.getInterfaceName();
        String uniqueId = this.getUniqueIdFromInvokeContext();
        Invoker invoker = this.findInvoker(interfaceName, uniqueId);
        return invoker.invoke(request);
    }

    /**
     * 结合请求标识选择 Triple 服务对应的调用器，命中后才能进入实际实现。
     *
     * @param interfaceName 业务接口名称
     * @param uniqueId 区分同接口服务实例分组的标识
     * @return 承接调用的执行入口
     */
    private Invoker findInvoker(String interfaceName, String uniqueId) {
        this.readLock.lock();
        try {
            if (this.uniqueIdInvokerMap.isEmpty()) {
                // invoker map is empty, can not find any invoker
                throw new SofaRpcException(RpcErrorType.SERVER_NOT_FOUND_INVOKER, "Cannot find service of [" +
                    interfaceName + "] with uniqueId [" + uniqueId + "]");
            }

            // try to find invoker
            Invoker invoker = this.uniqueIdInvokerMap.get(uniqueId);
            if (null == invoker) {
                if (StringUtils.isNotEmpty(uniqueId)) {
                    // there has unique id in request, should not fallback.
                    throw new SofaRpcException(RpcErrorType.SERVER_NOT_FOUND_INVOKER, "Cannot find service of [" +
                        interfaceName + "] with uniqueId [" + uniqueId + "]");
                }

                if (this.uniqueIdInvokerMap.size() > 1) {
                    // can not find invoker and there was more than one invoker exists
                    // not sure which one to use, invoke fail.
                    throw new SofaRpcException(RpcErrorType.SERVER_NOT_FOUND_INVOKER, "Cannot find service of [" +
                        interfaceName + "] with uniqueId [" + uniqueId + "]");
                }

                // can not find invoker, but there was only one invoker, use it.
                invoker = this.uniqueIdInvokerMap.values().stream().findFirst().get();
            }

            return invoker;
        } finally {
            this.readLock.unlock();
        }
    }

    /**
     * 返回解析当前服务业务类型的类加载器。
     *
     * @param sofaRequest RPC 请求
     * @return {@code ClassLoader} 类型的返回结果
     */
    public ClassLoader getServiceClassLoader(SofaRequest sofaRequest) {
        String uniqueName = this.getServiceUniqueName(sofaRequest);
        return ReflectCache.getServiceClassLoader(uniqueName);
    }

    /**
     * 通过{@code a.addAll} 合并一组元素，通过{@code a.add} 追加元素。
     *
     * @param sofaRequest RPC 请求
     * @param request 待处理的请求
     * @param callType 文本值
     * @return 解析出的本地反射方法
     */
    public Method getDeclaredMethod(SofaRequest sofaRequest, Request request, String callType) {
        String uniqueName = this.getServiceUniqueName(sofaRequest);
        List<String> argTypesList = request.getArgTypesList();
        if (RpcConstants.INVOKER_TYPE_SERVER_STREAMING.equals(callType)) {
            List<String> a = new ArrayList<>(argTypesList.size() + 1);
            a.addAll(argTypesList);
            a.add(SofaStreamObserver.class.getCanonicalName());
            argTypesList = a;
        }
        return ReflectCache.getOverloadMethodCache(uniqueName, sofaRequest.getMethodName(), argTypesList.toArray(new String[0]));
    }

    /**
     * 将处理交给{@link #findInvoker}。
     *
     * @param sofaRequest RPC 请求
     * @return 文本值
     */
    public String getServiceUniqueName(SofaRequest sofaRequest) {
        this.readLock.lock();
        try {
            Invoker invoker = this.findInvoker(sofaRequest.getInterfaceName(), getUniqueIdFromInvokeContext());
            ProviderConfig providerConfig = null;
            if (invoker instanceof ProviderProxyInvoker) {
                providerConfig = ((ProviderProxyInvoker) invoker).getProviderConfig();
            }
            if (providerConfig == null) {
                throw new SofaRpcException(RpcErrorType.SERVER_NOT_FOUND_INVOKER, "Cannot find providerConfig");
            }
            return ConfigUniqueNameGenerator.getUniqueName(providerConfig);
        } finally {
            this.readLock.unlock();
        }
    }

}
