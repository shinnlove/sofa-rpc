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

import com.alipay.sofa.rpc.core.request.SofaRequest;
import com.alipay.sofa.rpc.core.response.SofaResponse;

/**
 * 携带客户端在类名所示调用阶段的现场，供事件订阅者提取链路与耗时信息。
 *
 * ClientEndInvokeEvent
 *
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 */
public class ClientEndInvokeEvent implements Event {
    /** 待处理的请求。 */
    private final SofaRequest  request;

    /** 本次调用的响应。 */
    private final SofaResponse response;

    /** 导致操作失败的异常。 */
    private final Throwable    throwable;

    /**
     * 构造时保存待处理的请求和本次调用的响应。
     *
     * @param request 待处理的请求
     * @param response 本次调用的响应
     * @param throwable 导致操作失败的异常
     */
    public ClientEndInvokeEvent(SofaRequest request, SofaResponse response, Throwable throwable) {
        this.request = request;
        this.response = response;
        this.throwable = throwable;
    }

    /**
     * 返回待处理的请求。
     *
     * @return RPC 请求
     */
    public SofaRequest getRequest() {
        return request;
    }

    /**
     * 返回本次调用的响应。
     *
     * @return 携带业务结果或错误信息的 RPC 响应
     */
    public SofaResponse getResponse() {
        return response;
    }

    /**
     * 返回导致操作失败的异常。
     *
     * @return 异常原因
     */
    public Throwable getThrowable() {
        return throwable;
    }
}
