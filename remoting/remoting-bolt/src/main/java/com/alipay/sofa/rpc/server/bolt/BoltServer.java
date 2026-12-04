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
package com.alipay.sofa.rpc.server.bolt;

import com.alipay.remoting.RemotingServer;
import com.alipay.remoting.rpc.RpcServer;
import com.alipay.sofa.rpc.common.cache.ReflectCache;
import com.alipay.sofa.rpc.common.struct.NamedThreadFactory;
import com.alipay.sofa.rpc.common.threadpool.ThreadPoolConstant;
import com.alipay.sofa.rpc.config.ConfigUniqueNameGenerator;
import com.alipay.sofa.rpc.config.ProviderConfig;
import com.alipay.sofa.rpc.config.ServerConfig;
import com.alipay.sofa.rpc.context.RpcRuntimeContext;
import com.alipay.sofa.rpc.core.exception.SofaRpcRuntimeException;
import com.alipay.sofa.rpc.event.EventBus;
import com.alipay.sofa.rpc.event.ServerStartedEvent;
import com.alipay.sofa.rpc.event.ServerStoppedEvent;
import com.alipay.sofa.rpc.ext.Extension;
import com.alipay.sofa.rpc.invoke.Invoker;
import com.alipay.sofa.rpc.log.LogCodes;
import com.alipay.sofa.rpc.log.Logger;
import com.alipay.sofa.rpc.log.LoggerFactory;
import com.alipay.sofa.rpc.server.BusinessPool;
import com.alipay.sofa.rpc.server.Server;
import com.alipay.sofa.rpc.server.SofaRejectedExecutionHandler;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 维护服务唯一名到 Invoker 的进程内分发表，并将统一的 BoltServerProcessor 注册到底层 remoting server。
 * 实现入口见{@link #start}、{@link #threadPoolExecutorDestroy}。
 *
 * Bolt server 
 *
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 */
@Extension("bolt")
public class BoltServer implements Server {

    private static final Logger    LOGGER     = LoggerFactory.getLogger(BoltServer.class);

    /**
     * 是否已经启动
     */
    protected volatile boolean     started;

    /**
     * Bolt服务端
     */
    protected RemotingServer       remotingServer;

    /**
     * 服务端配置
     */
    protected ServerConfig         serverConfig;

    /**
     * BoltServerProcessor
     */
    protected BoltServerProcessor  boltServerProcessor;
    /**
     * 业务线程池
     */
    @Deprecated
    protected ThreadPoolExecutor   bizThreadPool;

    /**
     * 业务线程池, 也支持非池化的执行器
     */
    protected Executor             bizExecutor;

    /**
     * 服务唯一名到本地调用器的索引，发布时写入，请求到达时查询。
     *
     * Invoker列表，接口--> Invoker
     */
    protected Map<String, Invoker> invokerMap = new ConcurrentHashMap<String, Invoker>();

    /**
     * 将处理交给{@link #initExecutor}。
     *
     * @param serverConfig 监听端点与执行器配置
     * @see com.alipay.sofa.rpc.server.Server#init
     */
    @Override
    public void init(ServerConfig serverConfig) {
        this.serverConfig = serverConfig;
        bizExecutor = initExecutor(serverConfig);
        if (bizExecutor instanceof ThreadPoolExecutor) {
            bizThreadPool = (ThreadPoolExecutor) bizExecutor;
        }
        boltServerProcessor = new BoltServerProcessor(this);
    }

    /**
     * 按 ServerConfig 选择用户执行器或创建框架管理的业务线程池。
     *
     * 指定类型初始化线程池
     * @param serverConfig 监听端点与执行器配置
     * @return
     */
    protected Executor initExecutor(ServerConfig serverConfig) {
        Executor executor = BusinessPool.initExecutor(
            ThreadPoolConstant.BIZ_THREAD_NAME_PREFIX + serverConfig.getPort(), serverConfig);
        if (executor instanceof ThreadPoolExecutor) {
            configureThreadPoolExecutor((ThreadPoolExecutor) executor, serverConfig);
        }
        return executor;
    }

    /**
     * 针对 ThreadPoolExecutor 进行额外配置
     * @param executor
     * @param serverConfig
     */
    protected void configureThreadPoolExecutor(ThreadPoolExecutor executor, ServerConfig serverConfig) {
        executor.setRejectedExecutionHandler(new SofaRejectedExecutionHandler());
        if (serverConfig.isPreStartCore()) { // 初始化核心线程池
            executor.prestartAllCoreThreads();
        }
    }

    /**
     * 在启动保护下初始化底层 remoting server 并尝试启动；成功后才记录启动状态和服务端事件。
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
            // 生成Server对象
            remotingServer = initRemotingServer();
            try {
                if (remotingServer.start()) {
                    if (LOGGER.isInfoEnabled()) {
                        LOGGER.info("Bolt server has been bind to {}:{}", serverConfig.getBoundHost(),
                            serverConfig.getPort());
                    }
                } else {
                    throw new SofaRpcRuntimeException(LogCodes.getLog(LogCodes.ERROR_START_BOLT_SERVER));
                }
                started = true;

                if (EventBus.isEnable(ServerStartedEvent.class)) {
                    EventBus.post(new ServerStartedEvent(serverConfig, bizThreadPool));
                }

            } catch (SofaRpcRuntimeException e) {
                throw e;
            } catch (Exception e) {
                throw new SofaRpcRuntimeException(LogCodes.getLog(LogCodes.ERROR_START_BOLT_SERVER), e);
            }
        }
    }

    /**
     * 建立底层 RpcServer 并登记统一的 BoltServerProcessor，将 Bolt 的类型分发接到本框架的服务分发表。
     *
     * @return {@code RemotingServer} 类型的返回结果
     */
    protected RemotingServer initRemotingServer() {
        // 绑定到端口
        RemotingServer remotingServer = new RpcServer(serverConfig.getBoundHost(), serverConfig.getPort());
        remotingServer.registerUserProcessor(boltServerProcessor);
        return remotingServer;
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
     * 判断 {@code invokerMap} 中是否还有元素。
     *
     * @return 判断成立时返回 true
     * @see com.alipay.sofa.rpc.server.Server#hasNoEntry
     */
    @Override
    public boolean hasNoEntry() {
        return invokerMap.isEmpty();
    }

    /**
     * 停止底层服务端监听，更新对外暴露的启动状态。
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
            try {
                remotingServer.stop();
            } catch (IllegalStateException ignore) { // NOPMD
            }
            if (EventBus.isEnable(ServerStoppedEvent.class)) {
                EventBus.post(new ServerStoppedEvent(serverConfig));
            }
            remotingServer = null;
            started = false;
        }
    }

    /**
     * 在 invokerMap 中登记服务唯一名，同时为每个对外接口方法建立含参数签名的反射缓存。
     *
     * @param providerConfig 待发布服务的接口、实现与发布配置
     * @param instance {@code Invoker} 类型的 {@code instance}
     * @see com.alipay.sofa.rpc.server.Server#registerProcessor
     * @see com.alipay.sofa.rpc.common.cache.ReflectCache#putOverloadMethodCache
     */
    @Override
    public void registerProcessor(ProviderConfig providerConfig, Invoker instance) {
        // 缓存Invoker对象
        String key = ConfigUniqueNameGenerator.getUniqueName(providerConfig);
        invokerMap.put(key, instance);
        // 服务的加载器和方法索引使用同一个服务键，稍后接收线程可据此恢复本地执行环境。
        ReflectCache.registerServiceClassLoader(key, providerConfig.getProxyClass().getClassLoader());
        // 缓存接口的方法
        for (Method m : providerConfig.getProxyClass().getMethods()) {
            ReflectCache.putOverloadMethodCache(key, m);
        }
    }

    /**
     * 撤下服务调用器并清理反射缓存，按配置决定最后一个服务退出后是否停止监听。
     *
     * @param providerConfig 待发布服务的接口、实现与发布配置
     * @param closeIfNoEntry 布尔值
     * @see com.alipay.sofa.rpc.server.Server#unRegisterProcessor
     */
    @Override
    public void unRegisterProcessor(ProviderConfig providerConfig, boolean closeIfNoEntry) {
        // 取消缓存Invoker对象
        String key = ConfigUniqueNameGenerator.getUniqueName(providerConfig);
        invokerMap.remove(key);
        cleanReflectCache(providerConfig);
        // 如果最后一个需要关闭，则关闭
        if (closeIfNoEntry && invokerMap.isEmpty()) {
            stop();
        }
    }

    /**
     * 相关处理见{@link #destroyThreadPool}、{@link #stop}。
     *
     * @see com.alipay.sofa.rpc.base.Destroyable#destroy()
     */
    @Override
    public void destroy() {
        if (!started) {
            return;
        }
        int stopTimeout = serverConfig.getStopTimeout();
        destroyThreadPool(bizExecutor, stopTimeout);
        stop();
    }

    /**
     * 如果未设置有效的 stopWaitTime, 将直接触发 shutdown
     * @param executor
     * @param stopWaitTime
     */
    private void destroyThreadPool(Executor executor, int stopWaitTime) {
        if (stopWaitTime > 0) {
            if (executor instanceof ThreadPoolExecutor) {
                threadPoolExecutorDestroy((ThreadPoolExecutor) executor, stopWaitTime);
            } else if (executor instanceof ExecutorService) {
                executorServiceDestroy((ExecutorService) executor, stopWaitTime);
            }
        }
    }

    /**
     * 将在 stopWaitTime 时限到期时强制 shutdown
     * @param executor
     * @param stopWaitTime
     */
    private void threadPoolExecutorDestroy(ThreadPoolExecutor executor, int stopWaitTime) {
        AtomicInteger count = boltServerProcessor.processingCount;
        // 有正在执行的请求 或者 队列里有请求
        if (count.get() > 0 || executor.getQueue().size() > 0) {
            long start = RpcRuntimeContext.now();
            if (LOGGER.isInfoEnabled()) {
                LOGGER.info("There are {} call in processing and {} call in queue, wait {} ms to end",
                    count, executor.getQueue().size(), stopWaitTime);
            }
            while ((count.get() > 0 || executor.getQueue().size() > 0)
                && RpcRuntimeContext.now() - start < stopWaitTime) { // 等待返回结果
                try {
                    Thread.sleep(10);
                } catch (InterruptedException ignore) {
                }
            }
        }
        executor.shutdown();
    }

    /**
     * 针对 ExecutorService, shutdown 后仍然会处理 queue 内任务, 不用判断 queue
     * @param executorService
     * @param stopWaitTime
     */
    private void executorServiceDestroy(ExecutorService executorService, int stopWaitTime) {
        AtomicInteger count = boltServerProcessor.processingCount;
        // 有正在执行的请求 或者 队列里有请求
        if (count.get() > 0) {
            long start = RpcRuntimeContext.now();
            if (LOGGER.isInfoEnabled()) {
                LOGGER.info("There are {} call in processing, wait {} ms to end",
                    count, stopWaitTime);
            }
            while ((count.get() > 0)
                && RpcRuntimeContext.now() - start < stopWaitTime) { // 等待返回结果
                try {
                    Thread.sleep(10);
                } catch (InterruptedException ignore) {
                }
            }
        }
        executorService.shutdown();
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
    @Deprecated
    public ThreadPoolExecutor getBizThreadPool() {
        return bizThreadPool;
    }

    /**
     * 返回业务线程池, 也支持非池化的执行器。
     *
     * @return 执行器
     */
    public Executor getBizExecutor() {
        return bizExecutor;
    }

    /**
     * 得到 BoltServerProcessor
     * @return Bolt 处理器
     */
    public BoltServerProcessor getBoltServerProcessor() {
        return boltServerProcessor;
    }

    /**
     * 按请求的服务唯一名查进程内分发表，命中后才可以进入该服务的过滤器链。
     *
     * 找到服务端Invoker
     *
     * @param serviceName 服务名
     * @return Invoker对象
     */
    public Invoker findInvoker(String serviceName) {
        return invokerMap.get(serviceName);
    }

    /**
     * 按服务唯一名清除类加载器和方法签名缓存，配合撤销发布释放服务级资源。
     *
     * Clean Reflect Cache
     * @param providerConfig 待发布服务的接口、实现与发布配置
     */
    public void cleanReflectCache(ProviderConfig providerConfig) {
        String key = ConfigUniqueNameGenerator.getUniqueName(providerConfig);
        ReflectCache.unRegisterServiceClassLoader(key);
        ReflectCache.invalidateMethodCache(key);
        ReflectCache.invalidateMethodSigsCache(key);
        ReflectCache.invalidateOverloadMethodCache(key);
    }

    /**
     * 将处理交给{@link #configureThreadPoolExecutor}。
     *
     * @param serverConfig 监听端点与执行器配置
     * @return {@code ThreadPoolExecutor} 类型的返回结果
     */
    @Deprecated
    protected ThreadPoolExecutor initThreadPool(ServerConfig serverConfig) {
        ThreadPoolExecutor threadPool = BusinessPool.initPool(serverConfig);
        threadPool.setThreadFactory(new NamedThreadFactory(
            ThreadPoolConstant.BIZ_THREAD_NAME_PREFIX + serverConfig.getPort(), serverConfig.isDaemon()));
        configureThreadPoolExecutor(threadPool, serverConfig);
        return threadPool;
    }
}
