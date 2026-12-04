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
package com.alipay.sofa.rpc.common.threadpool.extension;

import com.alipay.sofa.rpc.common.threadpool.SofaExecutorFactory;
import com.alipay.sofa.common.thread.virtual.SofaVirtualThreadFactory;
import com.alipay.sofa.rpc.common.threadpool.ThreadPoolConstant;
import com.alipay.sofa.rpc.config.ServerConfig;
import com.alipay.sofa.rpc.ext.Extension;

import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 为框架任务创建执行器，具体实现决定线程与任务的调度方式。
 * 具体处理见{@link #buildNamePrefix}、{@link #createExecutor}。
 *
 * @author junyuan
 * @version VirtualThreadPoolFactory.java, v 0.1 2023年12月12日 11:11 junyuan Exp $
 */
@Extension(value = "virtual")
public class VirtualThreadPoolFactory implements SofaExecutorFactory {

    /**
     * 系统全局线程池计数器
     */
    private static final AtomicInteger POOL_COUNT = new AtomicInteger();

    /**
     * 根据当前服务或线程池配置构造任务执行器。
     *
     * @param namePrefix 文本值
     * @param serverConfig 监听端点与执行器配置
     * @return 执行器
     * @see com.alipay.sofa.rpc.common.threadpool.SofaExecutorFactory#createExecutor
     */
    @Override
    public Executor createExecutor(String namePrefix, ServerConfig serverConfig) {
        // virtual thread does not support any configs now
        return SofaVirtualThreadFactory.ofExecutorService(buildNamePrefix(namePrefix));
    }

    /**
     * 通过{@code POOL_COUNT.getAndIncrement} 领取原值后原子递增。
     *
     * refine virtual thread name
     * SOFA-originInput-0-VT123
     * @param namePrefix 文本值
     * @return
     */
    private String buildNamePrefix(String namePrefix) {
        StringBuilder sb = new StringBuilder();
        sb.append("SOFA-");
        sb.append(namePrefix);
        sb.append("-");
        sb.append(POOL_COUNT.getAndIncrement());
        sb.append("-");
        sb.append(ThreadPoolConstant.TYPE_PREFIX_VIRTUAL_TREAD);
        return sb.toString();
    }
}
