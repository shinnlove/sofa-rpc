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
package com.alipay.sofa.rpc.common.threadpool;

import com.alipay.sofa.rpc.config.ServerConfig;
import com.alipay.sofa.rpc.ext.Extensible;

import java.util.concurrent.Executor;

/**
 * 为框架任务创建执行器，具体实现决定线程与任务的调度方式。 具体处理见{@link #createExecutor}。
 *
 * @author junyuan
 * @version SofaExecutorFactory.java, v 0.1 2023年12月13日 20:02 junyuan Exp $
 */
@Extensible
public interface SofaExecutorFactory {

    /**
     * 根据当前服务或线程池配置构造任务执行器。
     *
     * @param namePrefix 文本值
     * @param serverConfig 监听端点与执行器配置
     * @return 执行器
     */
    Executor createExecutor(String namePrefix, ServerConfig serverConfig);
}
