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
package com.alipay.sofa.rpc.event;

import com.alipay.sofa.rpc.config.ServerConfig;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * 在对应的服务端处理阶段传递事件数据，供追踪和运行状态订阅者读取。
 *
 * @author <a href="mailto:lw111072@antfin.com">LiWei.Liangen</a>
 */
public class ServerStartedEvent implements Event {

    /** 监听端点与执行器配置。 */
    private final ServerConfig       serverConfig;

    /** 调度任务的线程池。 */
    private final ThreadPoolExecutor threadPoolExecutor;

    /**
     * 构造时保存监听端点与执行器配置和调度任务的线程池。
     *
     * @param serverConfig 监听端点与执行器配置
     * @param threadPoolExecutor 调度任务的线程池
     */
    public ServerStartedEvent(ServerConfig serverConfig, ThreadPoolExecutor threadPoolExecutor) {
        this.serverConfig = serverConfig;
        this.threadPoolExecutor = threadPoolExecutor;
    }

    /**
     * 返回监听端点与执行器配置。
     *
     * @return {@code ServerConfig} 类型的返回结果
     */
    public ServerConfig getServerConfig() {
        return serverConfig;
    }

    /**
     * 返回调度任务的线程池。
     *
     * @return {@code ThreadPoolExecutor} 类型的返回结果
     */
    public ThreadPoolExecutor getThreadPoolExecutor() {
        return threadPoolExecutor;
    }
}