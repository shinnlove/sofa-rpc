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
package com.alipay.sofa.rpc.codec;

import com.alipay.sofa.rpc.common.annotation.VisibleForTesting;
import com.alipay.sofa.rpc.common.utils.StringUtils;
import com.alipay.sofa.rpc.context.RpcInternalContext;
import com.alipay.sofa.rpc.core.exception.RpcErrorType;
import com.alipay.sofa.rpc.core.exception.SofaRpcException;
import com.alipay.sofa.rpc.log.LogCodes;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 定义对象编码与恢复的公共接口，协议适配层通过它传递请求或响应的内容。
 * 具体处理见{@link #registerGenericService}、{@link #addCustomSerializer}。
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 */
public abstract class AbstractSerializer implements Serializer {

    protected static Map<String, String> genericServiceMap = new ConcurrentHashMap<>();

    protected   Map<Class, CustomSerializer> customSerializers = new ConcurrentHashMap<>();

    /**
     * 使用当前消息和异常原因构造编解码阶段的错误。
     *
     * @param message 文本值
     * @return {@code SofaRpcException} 类型的返回结果
     */
    protected SofaRpcException buildSerializeError(String message) {
        return new SofaRpcException(getErrorCode(true), LogCodes.getLog(LogCodes.ERROR_SERIALIZER, message));
    }

    /**
     * 使用当前消息和异常原因构造编解码阶段的错误。
     *
     * @param message 文本值
     * @param throwable 导致操作失败的异常
     * @return {@code SofaRpcException} 类型的返回结果
     */
    protected SofaRpcException buildSerializeError(String message, Throwable throwable) {
        return new SofaRpcException(getErrorCode(true), LogCodes.getLog(LogCodes.ERROR_SERIALIZER, message), throwable);
    }

    /**
     * 使用当前消息和异常原因构造编解码阶段的错误。
     *
     * @param message 文本值
     * @return {@code SofaRpcException} 类型的返回结果
     */
    protected SofaRpcException buildDeserializeError(String message) {
        return new SofaRpcException(getErrorCode(false), LogCodes.getLog(LogCodes.ERROR_SERIALIZER, message));
    }

    /**
     * 使用当前消息和异常原因构造编解码阶段的错误。
     *
     * @param message 文本值
     * @param throwable 导致操作失败的异常
     * @return {@code SofaRpcException} 类型的返回结果
     */
    protected SofaRpcException buildDeserializeError(String message, Throwable throwable) {
        return new SofaRpcException(getErrorCode(false), LogCodes.getLog(LogCodes.ERROR_SERIALIZER, message), throwable);
    }

    /**
     * @param serialize true is serialize, false is deserialize.
     */
    private int getErrorCode(boolean serialize) {
        if (RpcInternalContext.getContext().isProviderSide()) {
            return serialize ? RpcErrorType.SERVER_SERIALIZE : RpcErrorType.SERVER_DESERIALIZE;
        } else if (RpcInternalContext.getContext().isConsumerSide()) {
            return serialize ? RpcErrorType.CLIENT_SERIALIZE : RpcErrorType.CLIENT_DESERIALIZE;
        } else {
            return RpcErrorType.UNKNOWN;
        }
    }

    //注册泛化接口对应的实际实现类型
    /**
     * 通过{@code genericServiceMap.put} 写入键值映射。
     *
     * @param serviceName 供服务索引使用的名称
     * @param className 类型名称
     */
    public static void registerGenericService(String serviceName, String className) {
        if (StringUtils.isNotBlank(serviceName) && StringUtils.isNotBlank(className)) {
            genericServiceMap.put(serviceName, className);
        }
    }

    /**
     * 委托 {@code genericServiceMap.clear} 处理。
     */
    @VisibleForTesting
    public static void clear() {
        genericServiceMap.clear();
    }

    protected CustomSerializer getObjCustomSerializer(Object obj) {
        if (obj == null) {
            return null;
        }
        return getCustomSerializer(obj.getClass());
    }

    /**
     * 定位对当前消息生效的定制序列化器，找不到时由调用方走默认路径。
     *
     * @param clazz 消息类型或其表示
     * @return {@code CustomSerializer} 类型的返回结果
     */
    protected CustomSerializer getCustomSerializer(Class clazz) {
        return customSerializers.get(clazz);
    }

    /**
     * 委托 {@code customSerializers.put} 处理。
     *
     * @param clazz 消息类型或其表示
     * @param serializerManager {@code CustomSerializer} 类型的 {@code serializerManager}
     */
    public void addCustomSerializer(Class clazz, CustomSerializer serializerManager) {
        customSerializers.put(clazz, serializerManager);
    }
}
