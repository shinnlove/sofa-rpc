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

import com.alipay.sofa.rpc.common.RpcConfigs;
import com.alipay.sofa.rpc.common.RpcOptions;
import com.alipay.sofa.rpc.common.cache.ReflectCache;
import com.alipay.sofa.rpc.common.struct.NamedThreadFactory;
import com.alipay.sofa.rpc.config.ConfigUniqueNameGenerator;
import com.alipay.sofa.rpc.config.ProviderConfig;
import com.alipay.sofa.rpc.config.ServerConfig;
import com.alipay.sofa.rpc.core.exception.SofaRpcRuntimeException;
import com.alipay.sofa.rpc.event.EventBus;
import com.alipay.sofa.rpc.event.ServerStartedEvent;
import com.alipay.sofa.rpc.ext.Extension;
import com.alipay.sofa.rpc.interceptor.ServerReqHeaderInterceptor;
import com.alipay.sofa.rpc.interceptor.TripleServerInterceptor;
import com.alipay.sofa.rpc.invoke.Invoker;
import com.alipay.sofa.rpc.log.LogCodes;
import com.alipay.sofa.rpc.log.Logger;
import com.alipay.sofa.rpc.log.LoggerFactory;
import com.alipay.sofa.rpc.proxy.ProxyFactory;
import com.alipay.sofa.rpc.server.BusinessPool;
import com.alipay.sofa.rpc.server.Server;
import com.alipay.sofa.rpc.server.SofaRejectedExecutionHandler;
import com.alipay.sofa.rpc.utils.SofaProtoUtils;
import io.grpc.BindableService;
import io.grpc.MethodDescriptor;
import io.grpc.ServerInterceptors;
import io.grpc.ServerMethodDefinition;
import io.grpc.ServerServiceDefinition;
import io.grpc.ServiceDescriptor;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import io.grpc.netty.shaded.io.netty.channel.EventLoopGroup;
import io.grpc.netty.shaded.io.netty.channel.ServerChannel;
import io.grpc.netty.shaded.io.netty.channel.epoll.EpollEventLoopGroup;
import io.grpc.netty.shaded.io.netty.channel.epoll.EpollServerSocketChannel;
import io.grpc.netty.shaded.io.netty.channel.nio.NioEventLoopGroup;
import io.grpc.netty.shaded.io.netty.channel.socket.nio.NioServerSocketChannel;
import io.grpc.protobuf.ProtoUtils;
import io.grpc.util.MutableHandlerRegistry;
import triple.Request;
import triple.Response;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 * 发布 Triple 服务，管理协议端口和向 gRPC 分发的服务描述。
 * 实现入口见{@link #registerProcessor}、{@link #createMethodDefinition}。
 *
 * Grpc server base on io.gprc
 *
 * @author LiangEn.LiWei
 * @date 2018.11.20 5:27 PM
 */
@Extension("tri")
public class TripleServer implements Server {

    /**
     * Logger
     */
    private static final Logger                                          LOGGER          = LoggerFactory
                                                                                             .getLogger(TripleServer.class);

    /**
     * 监听端点与执行器配置。
     *
     * server config
     */
    protected ServerConfig                                               serverConfig;

    /**
     * 组件是否已经启动。
     *
     * Is it already started
     */
    protected volatile boolean                                           started;

    /**
     * grpc server
     */
    protected io.grpc.Server                                             server;

    /**
     * service registry
     */
    protected MutableHandlerRegistry                                     handlerRegistry = new MutableHandlerRegistry();

    /**
     * The mapping relationship between interface BindableService and ServerServiceDefinition
     */
    protected ConcurrentHashMap<String, ServerServiceDefinition> serviceInfo     = new ConcurrentHashMap<>();

    /**
     * 服务唯一名到本地调用器的分发表。
     *
     * The mapping relationship between service name and unique id invoker
     */
    protected Map<String, UniqueIdInvoker>                               invokerMap = new ConcurrentHashMap<>();

    /**
     * Thread pool
     * @param serverConfig ServerConfig
     */
    private ThreadPoolExecutor                                           bizThreadPool;

    /**
     * lock
     */
    private Lock                                                         lock;

    /**
     * 相关处理见{@link #initThreadPool}、{@link #constructBossEventLoopGroup}。
     *
     * @param serverConfig 监听端点与执行器配置
     * @see com.alipay.sofa.rpc.server.Server#init
     */
    @Override
    public void init(ServerConfig serverConfig) {
        this.serverConfig = serverConfig;
        bizThreadPool = initThreadPool(serverConfig);
        server = NettyServerBuilder.forPort(serverConfig.getPort()).
            fallbackHandlerRegistry(handlerRegistry)
            .bossEventLoopGroup(constructBossEventLoopGroup())
            .workerEventLoopGroup(constructWorkerEventLoopGroup())
            .executor(bizThreadPool)
            .channelType(constructChannel())
            .maxInboundMetadataSize(RpcConfigs.getIntValue(RpcOptions.TRANSPORT_GRPC_MAX_INBOUND_METADATA_SIZE))
            .maxInboundMessageSize(RpcConfigs.getIntValue(RpcOptions.TRANSPORT_GRPC_MAX_INBOUND_MESSAGE_SIZE))
            .permitKeepAliveTime(1, TimeUnit.SECONDS)
            .permitKeepAliveWithoutCalls(true)
            .build();
        this.lock = new ReentrantLock();
    }

    private Class<? extends ServerChannel> constructChannel() {
        return serverConfig.isEpoll() ?
            EpollServerSocketChannel.class :
            NioServerSocketChannel.class;
    }

    private EventLoopGroup constructWorkerEventLoopGroup() {

        int workerThreads = serverConfig.getIoThreads();
        workerThreads = workerThreads <= 0 ? Runtime.getRuntime().availableProcessors() * 2 : workerThreads;
        NamedThreadFactory threadName =
                new NamedThreadFactory("SEV-WORKER-" + serverConfig.getPort(), serverConfig.isDaemon());
        EventLoopGroup workerGroup = serverConfig.isEpoll() ?
            new EpollEventLoopGroup(workerThreads, threadName) :
            new NioEventLoopGroup(workerThreads, threadName);

        return workerGroup;
    }

    /**
     * default as bolt
     *
     * @return
     */
    private EventLoopGroup constructBossEventLoopGroup() {
        NamedThreadFactory threadName =
                new NamedThreadFactory("SEV-BOSS-" + serverConfig.getPort(), serverConfig.isDaemon());
        EventLoopGroup bossGroup = serverConfig.isEpoll() ?
            new EpollEventLoopGroup(1, threadName) :
            new NioEventLoopGroup(1, threadName);
        return bossGroup;
    }

    /**
     * 向 {@code threadPool} 写入{@code threadFactory}、{@code rejectedExecutionHandler}。
     *
     * @param serverConfig 监听端点与执行器配置
     * @return {@code ThreadPoolExecutor} 类型的返回结果
     */
    protected ThreadPoolExecutor initThreadPool(ServerConfig serverConfig) {
        ThreadPoolExecutor threadPool = BusinessPool.initPool(serverConfig);
        threadPool.setThreadFactory(new NamedThreadFactory(
            "SEV-TRIPLE-BIZ-" + serverConfig.getPort(), serverConfig.isDaemon()));
        threadPool.setRejectedExecutionHandler(new SofaRejectedExecutionHandler());
        if (serverConfig.isPreStartCore()) { // 初始化核心线程池
            threadPool.prestartAllCoreThreads();
        }
        return threadPool;
    }

    /**
     * 通过{@code EventBus.post} 发布运行事件。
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
                server.start();
                if (LOGGER.isInfoEnabled()) {
                    LOGGER.info("Start the triple server at port {}", serverConfig.getPort());
                }
                if (EventBus.isEnable(ServerStartedEvent.class)) {
                    EventBus.post(new ServerStartedEvent(serverConfig, bizThreadPool));
                }
            } catch (SofaRpcRuntimeException e) {
                throw e;
            } catch (Exception e) {
                throw new SofaRpcRuntimeException(LogCodes.getLog(LogCodes.ERROR_START_SERVER_WITH_PORT, "grpc",
                    serverConfig.getPort()), e);
            }
            started = true;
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

    @Override
    public boolean hasNoEntry() {
        return false;
    }

    /**
     * 按组件生命周期调用 {@code server.shutdown}。
     *
     * @see com.alipay.sofa.rpc.server.Server#stop
     */
    @Override
    public void stop() {
        if (!started) {
            return;
        }
        try {
            // 关闭端口，不关闭线程池
            if (LOGGER.isInfoEnabled()) {
                LOGGER.info("Stop the triple server at port {}", serverConfig.getPort());
            }
            server.shutdown();
        } catch (Exception e) {
            LOGGER.error("Stop the triple server at port " + serverConfig.getPort() + " error !", e);
        }
        started = false;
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
        this.lock.lock();
        try {
            String key = ConfigUniqueNameGenerator.getUniqueName(providerConfig);
            ReflectCache.registerServiceClassLoader(key, providerConfig.getProxyClass().getClassLoader());
            // 缓存接口的方法
            for (Method m : providerConfig.getProxyClass().getMethods()) {
                ReflectCache.putOverloadMethodCache(key, m);
            }
            // wrap invoker to support unique id
            UniqueIdInvoker oldInvoker = this.invokerMap.putIfAbsent(providerConfig.getInterfaceId(), new UniqueIdInvoker());
            if (null != oldInvoker) {
                // this service has already registered into grpc server,
                // we only need register given invoker into unique id invoker.
                if (!oldInvoker.registerInvoker(providerConfig, instance)) {
                    throw new IllegalStateException("Can not expose service with interface:" + providerConfig.getInterfaceId() + " and unique id: " + providerConfig.getUniqueId());
                }
                return;
            }

            UniqueIdInvoker uniqueIdInvoker = this.invokerMap.get(providerConfig.getInterfaceId());
            if (!uniqueIdInvoker.registerInvoker(providerConfig, instance)) {
                throw new IllegalStateException("Can not expose service with interface:" + providerConfig.getInterfaceId() + " and unique id: " + providerConfig.getUniqueId());
            }

            ServerServiceDefinition serviceDefinition = getServerServiceDefinition(providerConfig, uniqueIdInvoker);
            this.serviceInfo.put(providerConfig.getInterfaceId(), serviceDefinition);
            ServerServiceDefinition ssd = this.handlerRegistry.addService(serviceDefinition);
            if (ssd != null) {
                throw new IllegalStateException("Can not expose service with same name:" +
                    serviceDefinition.getServiceDescriptor().getName());
            }
        } catch (Exception e) {
            String msg = "Register triple service error";
            LOGGER.error(msg, e);
            throw new SofaRpcRuntimeException(msg, e);
        } finally {
            this.lock.unlock();
        }
    }

    /**
     * 相关处理见{@link #buildSofaServiceDef}、{@link #buildInterceptorChain}。
     *
     * @param providerConfig 待发布服务的接口、实现与发布配置
     * @param uniqueIdInvoker {@code UniqueIdInvoker} 类型的 {@code uniqueIdInvoker}
     * @return {@code ServerServiceDefinition} 类型的返回结果
     */
    private ServerServiceDefinition getServerServiceDefinition(ProviderConfig providerConfig, UniqueIdInvoker uniqueIdInvoker) {
        // create service definition
        ServerServiceDefinition serviceDef;
        if (SofaProtoUtils.isProtoClass(providerConfig.getRef())) {
            // refer is BindableService
            this.setBindableProxiedImpl(providerConfig, uniqueIdInvoker);
            BindableService bindableService = (BindableService) providerConfig.getRef();
            serviceDef = bindableService.bindService();
        } else {
            GenericServiceImpl genericService = new GenericServiceImpl(uniqueIdInvoker);
            genericService.setProxiedImpl(genericService);
            serviceDef = buildSofaServiceDef(genericService, providerConfig);
        }

        List<TripleServerInterceptor> interceptorList = buildInterceptorChain(serviceDef);
        ServerServiceDefinition serviceDefinition = ServerInterceptors.intercept(
            serviceDef, interceptorList);
        return serviceDefinition;
    }

    /**
     * 通过{@code method.invoke} 通过反射执行业务方法。
     *
     * @param providerConfig 待发布服务的接口、实现与发布配置
     * @param invoker 承接后续调用的执行入口
     */
    private void setBindableProxiedImpl(ProviderConfig providerConfig, Invoker invoker) {
        Class<?> implClass = providerConfig.getRef().getClass();
        try {
            Method method = implClass.getMethod("setProxiedImpl", providerConfig.getProxyClass());
            Object obj = ProxyFactory.buildProxy(providerConfig.getProxy(), providerConfig.getProxyClass(), invoker);
            method.invoke(providerConfig.getRef(), obj);
        } catch (NoSuchMethodException e) {
            LOGGER
                    .info(
                            "{} don't hava method setProxiedImpl, will treated as origin provider service instead of grpc service.",
                            implClass);
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Failed to set sofa proxied service impl to stub, please make sure your stub "
                            + "was generated by the sofa-protoc-compiler.", e);
        }
    }

    /**
     * 将处理交给{@link #createMethodDefinition}。
     *
     * @param genericService {@code GenericServiceImpl} 类型的 {@code genericService}
     * @param providerConfig 待发布服务的接口、实现与发布配置
     * @return {@code ServerServiceDefinition} 类型的返回结果
     */
    private ServerServiceDefinition buildSofaServiceDef(GenericServiceImpl genericService,
                                                        ProviderConfig providerConfig) {
        ServerServiceDefinition templateDefinition = genericService.bindService();
        List<MethodDescriptor<Request, Response>> methodDescriptor = getMethodDescriptor(providerConfig);
        List<ServerMethodDefinition<Request, Response>> methodDefs = createMethodDefinition(templateDefinition,methodDescriptor);
        // Bind the actual service to a specific method in the generic service
        ServerServiceDefinition.Builder builder = ServerServiceDefinition.builder(getServiceDescriptor(
            templateDefinition, providerConfig, methodDescriptor));
        for (ServerMethodDefinition<Request, Response> methodDef : methodDefs) {
            builder.addMethod(methodDef);
        }
        return builder.build();
    }

    /**
     * 通过{@code serverMethodDefinitions.add} 追加元素。
     *
     * @param geneticServiceDefinition {@code ServerServiceDefinition} 类型的 {@code geneticServiceDefinition}
     * @param serviceMethods 列表
     * @return 列表
     */
    private List<ServerMethodDefinition<Request,Response>> createMethodDefinition(ServerServiceDefinition geneticServiceDefinition, List<MethodDescriptor<Request, Response>> serviceMethods){
            Collection<ServerMethodDefinition<?, ?>> genericServiceMethods = geneticServiceDefinition.getMethods();
            List<ServerMethodDefinition<Request,Response>> serverMethodDefinitions = new ArrayList<>();
            //Map ture service method to certain generic service method.
            for (ServerMethodDefinition<?,?> genericMethods : genericServiceMethods){
                for(MethodDescriptor<Request,Response> methodDescriptor : serviceMethods){

                    if(methodDescriptor.getType().equals(genericMethods.getMethodDescriptor().getType())){

                        ServerMethodDefinition<Request,Response> genericMeth = (ServerMethodDefinition<Request, Response>) genericMethods;

                        serverMethodDefinitions.add(
                                ServerMethodDefinition.create(methodDescriptor, genericMeth.getServerCallHandler())
                        );
                    }
                }
            }
            return serverMethodDefinitions;
    }


    private ServiceDescriptor getServiceDescriptor(ServerServiceDefinition template, ProviderConfig providerConfig,
                                                   List<MethodDescriptor<Request, Response>> methodDescriptors) {
        String serviceName = providerConfig.getInterfaceId();
        ServiceDescriptor.Builder builder = ServiceDescriptor.newBuilder(serviceName)
            .setSchemaDescriptor(template.getServiceDescriptor().getSchemaDescriptor());
        for (MethodDescriptor<Request, Response> methodDescriptor : methodDescriptors) {
            builder.addMethod(methodDescriptor);
        }
        return builder.build();

    }

    /**
     * 通过{@code result.add} 追加元素。
     *
     * @param providerConfig 待发布服务的接口、实现与发布配置
     * @return 列表
     */
    private List<MethodDescriptor<Request, Response>> getMethodDescriptor(ProviderConfig providerConfig) {
        List<MethodDescriptor<Request, Response>> result = new ArrayList<>();
        Set<String> methodNames = SofaProtoUtils.getMethodNames(providerConfig.getInterfaceId());
        Map<String, String> streamCallTypeMap = SofaProtoUtils.cacheStreamCallType(providerConfig.getProxyClass());
        for (String name : methodNames) {
            MethodDescriptor.MethodType methodType = SofaProtoUtils.mapGrpcCallType(streamCallTypeMap.get(name));
            MethodDescriptor<Request, Response> methodDescriptor = MethodDescriptor.<Request, Response>newBuilder()
                    .setType(methodType)
                    .setFullMethodName(generateFullMethodName(providerConfig.getInterfaceId(), name))
                    .setSampledToLocalTracing(true)
                    .setRequestMarshaller(ProtoUtils.marshaller(
                            Request.getDefaultInstance()))
                    .setResponseMarshaller(ProtoUtils.marshaller(
                            Response.getDefaultInstance()))
                    .build();
            result.add(methodDescriptor);
        }
        return result;
    }

    /**
     * 通过{@code interceptorList.add} 追加元素。
     *
     * build chain
     *
     * @param serviceDef {@code ServerServiceDefinition} 类型的 {@code serviceDef}
     * @return
     */
    protected List<TripleServerInterceptor> buildInterceptorChain(ServerServiceDefinition serviceDef) {
        List<TripleServerInterceptor> interceptorList = new ArrayList<>();
        interceptorList.add(new ServerReqHeaderInterceptor(serviceDef));
        return interceptorList;
    }

    /**
     * 相关处理见{@link #cleanReflectCache}、{@link #stop}。
     *
     * @param providerConfig 待发布服务的接口、实现与发布配置
     * @param closeIfNoEntry 布尔值
     * @see com.alipay.sofa.rpc.server.Server#unRegisterProcessor
     */
    @Override
    public void unRegisterProcessor(ProviderConfig providerConfig, boolean closeIfNoEntry) {
        this.lock.lock();
        cleanReflectCache(providerConfig);
        try {
            ServerServiceDefinition serverServiceDefinition = this.serviceInfo.get(providerConfig.getInterfaceId());
            UniqueIdInvoker uniqueIdInvoker = this.invokerMap.get(providerConfig.getInterfaceId());
            if (null != uniqueIdInvoker) {
                uniqueIdInvoker.unRegisterInvoker(providerConfig);
                if (!uniqueIdInvoker.hasInvoker()) {
                    this.invokerMap.remove(providerConfig.getInterfaceId());
                    this.handlerRegistry.removeService(serverServiceDefinition);
                    this.serviceInfo.remove(providerConfig.getInterfaceId());
                }
            } else {
                this.handlerRegistry.removeService(serverServiceDefinition);
            }
        } catch (Exception e) {
            LOGGER.error("Unregister triple service error", e);
        } finally {
            this.lock.unlock();
        }
        if (closeIfNoEntry && invokerMap.isEmpty()) {
            stop();
        }
    }

    /**
     * 在服务卸载时清理关联的反射元数据，使旧实现能正常退出。
     *
     * @param providerConfig 待发布服务的接口、实现与发布配置
     */
    public void cleanReflectCache(ProviderConfig providerConfig) {
        String key = ConfigUniqueNameGenerator.getUniqueName(providerConfig);
        ReflectCache.unRegisterServiceClassLoader(key);
        ReflectCache.invalidateMethodCache(key);
        ReflectCache.invalidateMethodSigsCache(key);
        ReflectCache.invalidateOverloadMethodCache(key);
    }

    @Override
    public void destroy() {
        stop();
        server = null;
    }

    @Override
    public void destroy(DestroyHook hook) {
        if (hook != null) {
            hook.preDestroy();
        }
        destroy();
        if (hook != null) {
            hook.postDestroy();
        }
    }

    /**
     * 得到业务线程池
     *
     * @return 业务线程池
     */
    public ThreadPoolExecutor getBizThreadPool() {
        return bizThreadPool;
    }

}