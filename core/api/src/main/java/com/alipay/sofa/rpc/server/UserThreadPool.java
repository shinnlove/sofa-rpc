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
package com.alipay.sofa.rpc.server;

import com.alipay.sofa.rpc.common.struct.NamedThreadFactory;
import com.alipay.sofa.rpc.common.utils.ThreadPoolUtils;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 参与服务端受理、调度或拒绝请求的流程，区分接口执行和传输线程的职责。
 * 具体处理见{@link #buildExecutor}、{@link #destroy}。
 *
 * 给用户配置的自定义业务线程池
 * <p>
 * 
 * @author <a href=mailto:zhanggeng.zg@antfin.com>GengZhang</a>
 */
public class UserThreadPool {
    public static final String         DEFAUT_POOL_NAME  = "SofaUserProcessor";
    private static final AtomicInteger POOL_NAME_COUNTER = new AtomicInteger(0);

    public UserThreadPool() {
        this.threadPoolName = DEFAUT_POOL_NAME + "-" + POOL_NAME_COUNTER.getAndIncrement();
    }

    /**
     * 构造时保存线程名字。
     *
     * @param uniqueThreadPoolName 文本值
     */
    public UserThreadPool(String uniqueThreadPoolName) {
        this.threadPoolName = uniqueThreadPoolName;
    }

    /**
     * 核心线程池
     *
     * @see ThreadPoolExecutor#corePoolSize
     */
    private int                           corePoolSize    = 10;

    /**
     * 最大线程池
     *
     * @see ThreadPoolExecutor#maximumPoolSize
     */
    private int                           maximumPoolSize = 100;

    /**
     * 线程回收时间（毫秒）
     *
     * @see ThreadPoolExecutor#keepAliveTime
     */
    private int                           keepAliveTime   = 300000;

    /**
     * 队列大小
     *
     * @see ThreadPoolExecutor#getQueue()
     */
    private int                           queueSize       = 0;

    /**
     * 线程名字
     *
     * @see ThreadPoolExecutor#threadFactory#threadPoolName
     */
    private String                        threadPoolName;

    /**
     * 是否关闭核心线程池
     *
     * @see ThreadPoolExecutor#allowCoreThreadTimeOut
     */
    private boolean                       allowCoreThreadTimeOut;

    /**
     * 是否初始化核心线程池
     *
     * @see ThreadPoolExecutor#prestartAllCoreThreads
     */
    private boolean                       prestartAllCoreThreads;

    /**
     * 线程池
     */
    @Deprecated
    transient volatile ThreadPoolExecutor executor;
    transient volatile Executor           userExecutor;

    private Lock                          lock            = new ReentrantLock();

    /**
     * 初始化线程池
     */
    public void init() {
        userExecutor = buildExecutor();
    }

    protected Executor buildExecutor() {
        ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(corePoolSize, maximumPoolSize, keepAliveTime,
            TimeUnit.MILLISECONDS,
            ThreadPoolUtils.buildQueue(queueSize), new NamedThreadFactory(threadPoolName));
        if (allowCoreThreadTimeOut) {
            threadPoolExecutor.allowCoreThreadTimeOut(true);
        }
        if (prestartAllCoreThreads) {
            threadPoolExecutor.prestartAllCoreThreads();
        }
        threadPoolExecutor.setRejectedExecutionHandler(new SofaRejectedExecutionHandler());
        return threadPoolExecutor;
    }

    /**
     * 销毁线程池.
     */
    public void destroy() {
        if (executor != null) {
            executor.shutdown();
        }
    }

    /**
     * 返回核心线程池。
     *
     * Gets core pool size.
     *
     * @return the core pool size
     */
    public int getCorePoolSize() {
        return corePoolSize;
    }

    /**
     * 设置核心线程池。
     *
     * Sets core pool size.
     *
     * @param corePoolSize the core pool size
     * @return the core pool size
     */
    public UserThreadPool setCorePoolSize(int corePoolSize) {
        this.corePoolSize = corePoolSize;
        return this;
    }

    /**
     * 返回最大线程池。
     *
     * Gets maximum pool size.
     *
     * @return the maximum pool size
     */
    public int getMaximumPoolSize() {
        return maximumPoolSize;
    }

    /**
     * 设置最大线程池。
     *
     * Sets maximum pool size.
     *
     * @param maximumPoolSize the maximum pool size
     * @return the maximum pool size
     */
    public UserThreadPool setMaximumPoolSize(int maximumPoolSize) {
        this.maximumPoolSize = maximumPoolSize;
        return this;
    }

    /**
     * 返回队列大小。
     *
     * Gets queue size.
     *
     * @return the queue size
     */
    public int getQueueSize() {
        return queueSize;
    }

    /**
     * 设置队列大小。
     *
     * Sets queue size.
     *
     * @param queueSize the queue size
     * @return the queue size
     */
    public UserThreadPool setQueueSize(int queueSize) {
        this.queueSize = queueSize;
        return this;
    }

    /**
     * 返回线程名字。
     *
     * Gets thread pool name.
     *
     * @return the thread pool name
     */
    public String getThreadPoolName() {
        return threadPoolName;
    }

    /**
     * 设置线程名字。
     *
     * Sets thread pool name.
     *
     * @param threadPoolName the thread pool name
     * @return the thread pool name
     */
    public UserThreadPool setThreadPoolName(String threadPoolName) {
        this.threadPoolName = threadPoolName;
        return this;
    }

    /**
     * 判断是否关闭核心线程池。
     *
     * Is allow core thread time out boolean.
     *
     * @return the boolean
     */
    public boolean isAllowCoreThreadTimeOut() {
        return allowCoreThreadTimeOut;
    }

    /**
     * 设置是否关闭核心线程池。
     *
     * Sets allow core thread time out.
     *
     * @param allowCoreThreadTimeOut the allow core thread time out
     * @return the allow core thread time out
     */
    public UserThreadPool setAllowCoreThreadTimeOut(boolean allowCoreThreadTimeOut) {
        this.allowCoreThreadTimeOut = allowCoreThreadTimeOut;
        return this;
    }

    /**
     * 判断是否初始化核心线程池。
     *
     * Is prestart all core threads boolean.
     *
     * @return the boolean
     */
    public boolean isPrestartAllCoreThreads() {
        return prestartAllCoreThreads;
    }

    /**
     * 设置是否初始化核心线程池。
     *
     * Sets prestart all core threads.
     *
     * @param prestartAllCoreThreads the prestart all core threads
     * @return the prestart all core threads
     */
    public UserThreadPool setPrestartAllCoreThreads(boolean prestartAllCoreThreads) {
        this.prestartAllCoreThreads = prestartAllCoreThreads;
        return this;
    }

    /**
     * 返回线程回收时间（毫秒）。
     *
     * Gets keep alive time.
     *
     * @return the keep alive time
     */
    public int getKeepAliveTime() {
        return keepAliveTime;
    }

    /**
     * 设置线程回收时间（毫秒）。
     *
     * Sets keep alive time.
     *
     * @param keepAliveTime the keep alive time
     * @return the keep alive time
     */
    public UserThreadPool setKeepAliveTime(int keepAliveTime) {
        this.keepAliveTime = keepAliveTime;
        return this;
    }

    /**
     * Gets executor.
     *
     * @return the executor
     */
    @Deprecated
    public ThreadPoolExecutor getExecutor() {
        if (executor == null) {
            Executor tmp = getUserExecutor();
            if (tmp instanceof ThreadPoolExecutor) {
                executor = (ThreadPoolExecutor) tmp;
            }
        }
        return executor;
    }

    /**
     * 将处理交给{@link #init}。
     *
     * @return 执行器
     */
    public Executor getUserExecutor() {
        if (userExecutor == null) {
            lock.lock();
            try {
                if (userExecutor == null) {
                    init();
                }
            } finally {
                lock.unlock();
            }
        }
        return userExecutor;
    }
}
