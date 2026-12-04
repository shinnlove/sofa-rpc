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
package com.alipay.sofa.rpc.transport;

import java.util.concurrent.Executor;

/**
 * 在消费者侧描述、持有或操作传输，使上层能用统一契约向所选实例发送请求。
 * 具体处理见{@link #onResponse}、{@link #onException}。
 *
 * 客户端处理器
 *
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 * @since 5.4.0
 */
public interface ClientHandler {

    /**
     * On response received.
     *
     * @param result response
     */
    void onResponse(final Object result);

    /**
     * On exception caught.
     *
     * @param e exception
     */
    void onException(final Throwable e);

    /**
     * 返回执行本步骤任务的线程执行器。
     *
     * User defined executor.
     *
     * @return executor
     */
    Executor getExecutor();
}
