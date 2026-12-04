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
package com.alipay.sofa.rpc.server.http;

import com.alipay.sofa.rpc.common.cache.ReflectCache;
import com.alipay.sofa.rpc.common.struct.NamedThreadFactory;
import com.alipay.sofa.rpc.common.utils.ClassTypeUtils;
import com.alipay.sofa.rpc.common.utils.StringUtils;
import com.alipay.sofa.rpc.config.ProviderConfig;
import com.alipay.sofa.rpc.config.ServerConfig;
import com.alipay.sofa.rpc.core.exception.SofaRpcRuntimeException;
import com.alipay.sofa.rpc.event.EventBus;
import com.alipay.sofa.rpc.event.ServerStartedEvent;
import com.alipay.sofa.rpc.event.ServerStoppedEvent;
import com.alipay.sofa.rpc.invoke.Invoker;
import com.alipay.sofa.rpc.log.LogCodes;
import com.alipay.sofa.rpc.server.BusinessPool;
import com.alipay.sofa.rpc.server.Server;
import com.alipay.sofa.rpc.server.SofaRejectedExecutionHandler;
import com.alipay.sofa.rpc.transport.ServerTransport;
import com.alipay.sofa.rpc.transport.ServerTransportConfig;
import com.alipay.sofa.rpc.transport.ServerTransportFactory;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 配置并管理 HTTP 协议的服务端监听与请求受理。
 * 具体处理见{@link #convertConfig}、{@link #registerProcessor}。
 *
 * HttpServer for HTTP/1.1 and HTTP/2
 *
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 * @since 5.4.0
 */
public abstract class AbstractHttpServer implements Server {

    /** 持有当前组件或数据的容器。 */
    protected final String container;

    /**
     * 构造时保存持有当前组件或数据的容器。
     *
     * @param container 持有当前组件或数据的容器
     */
    public AbstractHttpServer(String container) {
        this.container = container;
    }

    /**
     * 是否已经启动
     */
    protected volatile boolean      started;

    /**
     * 服务端配置
     */
    protected ServerConfig          serverConfig;

    /**
     * Server transport config
     */
    protected ServerTransportConfig serverTransportConfig;

    /**
     * 处理入站请求的服务端组件。
     *
     * Http Server handler
     */
    protected HttpServerHandler     serverHandler;

    /**
     * 服务端通讯层
     */
    private ServerTransport         serverTransport;

    /**
     * 业务线程池
     */
    protected ThreadPoolExecutor    bizThreadPool;

    /**
     * 相关处理见{@link #convertConfig}、{@link #initThreadPool}。
     *
     * @param serverConfig 监听端点与执行器配置
     * @see com.alipay.sofa.rpc.server.Server#init
     */
    @Override
    public void init(ServerConfig serverConfig) {
        this.serverConfig = serverConfig;
        this.serverTransportConfig = convertConfig(serverConfig);
        // 启动线程池
        this.bizThreadPool = initThreadPool(serverConfig);
        // 服务端处理器
        this.serverHandler = new HttpServerHandler();

        // set default transport config
        this.serverTransportConfig.setContainer(container);
        this.serverTransportConfig.setServerHandler(serverHandler);
    }

    /**
     * 向 {@code threadPool} 写入{@code threadFactory}、{@code rejectedExecutionHandler}。
     *
     * @param serverConfig 监听端点与执行器配置
     * @return {@code ThreadPoolExecutor} 类型的返回结果
     */
    protected ThreadPoolExecutor initThreadPool(ServerConfig serverConfig) {
        ThreadPoolExecutor threadPool = BusinessPool.initPool(serverConfig);
        threadPool.setThreadFactory(new NamedThreadFactory("SEV-" + serverConfig.getProtocol().toUpperCase()
            + "-BIZ-" + serverConfig.getPort(), serverConfig.isDaemon()));
        threadPool.setRejectedExecutionHandler(new SofaRejectedExecutionHandler());
        if (serverConfig.isPreStartCore()) { // 初始化核心线程池
            threadPool.prestartAllCoreThreads();
        }
        return threadPool;
    }

    /**
     * 将处理交给{@link #initThreadPool}。
     *
     * @see com.alipay.sofa.rpc.server.Server#start
     */
    @Override
    public void start() {
        if (started) {
            return;
        }
        synchronized (this) {
            if (started) {
                return;
            }
            try {
                // 启动线程池
                this.bizThreadPool = initThreadPool(serverConfig);
                this.serverHandler.setBizThreadPool(bizThreadPool);
                serverTransport = ServerTransportFactory.getServerTransport(serverTransportConfig);
                started = serverTransport.start();

                if (started) {
                    if (EventBus.isEnable(ServerStartedEvent.class)) {
                        EventBus.post(new ServerStartedEvent(serverConfig, bizThreadPool));
                    }
                }
            } catch (SofaRpcRuntimeException e) {
                throw e;
            } catch (Exception e) {
                throw new SofaRpcRuntimeException(LogCodes.getLog(LogCodes.ERROR_START_SERVER, "HTTP/2"), e);
            }
        }
    }

    /**
     * 返回组件是否已经启动。
     *
     * @return 判断成立时返回 true
     * @see com.alipay.sofa.rpc.server.Server#isStarted
     */
    @Override
    public boolean isStarted() {
        return started;
    }

    /**
     * 判断 {@code serverHandler} 中是否还有元素。
     *
     * @return 判断成立时返回 true
     * @see com.alipay.sofa.rpc.server.Server#hasNoEntry
     */
    @Override
    public boolean hasNoEntry() {
        return serverHandler.isEmpty();
    }

    /**
     * 通过{@code EventBus.post} 发布运行事件。
     *
     * @see com.alipay.sofa.rpc.server.Server#stop
     */
    @Override
    public void stop() {
        if (!started) {
            return;
        }
        synchronized (this) {
            if (!started) {
                return;
            }
            // 关闭端口，不关闭线程池
            serverTransport.stop();
            serverTransport = null;

            // 关闭线程池
            if (bizThreadPool != null) {
                bizThreadPool.shutdown();
                bizThreadPool = null;
                serverHandler.setBizThreadPool(null);
            }

            started = false;

            if (EventBus.isEnable(ServerStoppedEvent.class)) {
                EventBus.post(new ServerStoppedEvent(serverConfig));
            }
        }
    }

    /**
     * 将处理器与它所匹配的分发键关联起来，后续命中该键的请求从这里进入。
     *
     * @param providerConfig 待发布服务的接口、实现与发布配置
     * @param instance {@code Invoker} 类型的 {@code instance}
     * @see com.alipay.sofa.rpc.server.Server#registerProcessor
     */
    @Override
    public void registerProcessor(ProviderConfig providerConfig, Invoker instance) {
        // 缓存Invoker对象
        String serviceName = getUniqueName(providerConfig);
        serverHandler.getInvokerMap().put(serviceName, instance);
        // 解析方法，不支持方法重载
        Class itfClass = providerConfig.getProxyClass();
        HashMap<String, Method> methodsLimit = new HashMap<String, Method>(16);
        for (Method method : itfClass.getMethods()) {
            String methodName = method.getName();
            if (methodsLimit.containsKey(methodName)) {
                // 重名的方法
                throw new SofaRpcRuntimeException(LogCodes.getLog(LogCodes.ERROR_OVERLOADING_METHOD,
                    itfClass.getName(), methodName));
            }
            methodsLimit.put(methodName, method);
        }

        for (Map.Entry<String, Method> entry : methodsLimit.entrySet()) {
            // 缓存接口的方法
            ReflectCache.putMethodCache(serviceName, entry.getValue());
            ReflectCache.putMethodSigsCache(serviceName, entry.getKey(),
                ClassTypeUtils.getTypeStrs(entry.getValue().getParameterTypes(), true));
        }
    }

    /**
     * 将处理交给{@link #stop}。
     *
     * @param providerConfig 待发布服务的接口、实现与发布配置
     * @param closeIfNoEntry 布尔值
     * @see com.alipay.sofa.rpc.server.Server#unRegisterProcessor
     */
    @Override
    public void unRegisterProcessor(ProviderConfig providerConfig, boolean closeIfNoEntry) {
        if (!started) {
            return;
        }
        // 取消缓存Invoker对象
        String key = getUniqueName(providerConfig);
        serverHandler.getInvokerMap().remove(key);
        // 如果最后一个需要关闭，则关闭
        if (closeIfNoEntry && serverHandler.getInvokerMap().size() == 0) {
            stop();
        }
    }

    private String getUniqueName(ProviderConfig providerConfig) {
        String uniqueId = providerConfig.getUniqueId();
        return providerConfig.getInterfaceId() + (StringUtils.isEmpty(uniqueId) ? StringUtils.EMPTY : ":" + uniqueId);
    }

    /**
     * 将处理交给{@link #stop}。
     *
     * @see com.alipay.sofa.rpc.base.Destroyable#destroy()
     */
    @Override
    public void destroy() {
        if (!started) {
            return;
        }

        stop();
        serverHandler = null;
    }

    @Override
    public void destroy(DestroyHook hook) {
        hook.preDestroy();
        destroy();
        hook.postDestroy();
    }

    /**
     * 返回业务线程池。
     *
     * @return {@code ThreadPoolExecutor} 类型的返回结果
     */
    public ThreadPoolExecutor getBizThreadPool() {
        return bizThreadPool;
    }

    /**
     * ServerConfig转ServerTransportConfig
     *
     * @param serverConfig 服务端配置
     * @return ServerTransportConfig 服务传输层配置
     */
    private static ServerTransportConfig convertConfig(ServerConfig serverConfig) {
        ServerTransportConfig serverTransportConfig = new ServerTransportConfig();
        serverTransportConfig.setPort(serverConfig.getPort());
        serverTransportConfig.setProtocolType(serverConfig.getProtocol());
        serverTransportConfig.setHost(serverConfig.getBoundHost());
        serverTransportConfig.setContextPath(serverConfig.getContextPath());
        serverTransportConfig.setBizMaxThreads(serverConfig.getMaxThreads());
        serverTransportConfig.setBizPoolType(serverConfig.getThreadPoolType());
        serverTransportConfig.setIoThreads(serverConfig.getIoThreads());
        serverTransportConfig.setChannelListeners(serverConfig.getOnConnect());
        serverTransportConfig.setMaxConnection(serverConfig.getAccepts());
        serverTransportConfig.setPayload(serverConfig.getPayload());
        serverTransportConfig.setTelnet(serverConfig.isTelnet());
        serverTransportConfig.setUseEpoll(serverConfig.isEpoll());
        serverTransportConfig.setBizPoolQueueType(serverConfig.getQueueType());
        serverTransportConfig.setBizPoolQueues(serverConfig.getQueues());
        serverTransportConfig.setDaemon(serverConfig.isDaemon());
        serverTransportConfig.setParameters(serverConfig.getParameters());
        serverTransportConfig.setContainer(serverConfig.getTransport());
        return serverTransportConfig;
    }

}
