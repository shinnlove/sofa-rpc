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
package com.alipay.sofa.rpc.event.rest;

import com.alipay.sofa.rpc.event.Event;
import org.jboss.resteasy.plugins.server.netty.NettyHttpRequest;
import org.jboss.resteasy.plugins.server.netty.NettyHttpResponse;

/**
 * 将 REST 收发阶段的信息交给度量或追踪机制。
 *
 * RestServerSendEvent
 *
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 */
public class RestServerSendEvent implements Event {

    /** 待处理的请求。 */
    private final NettyHttpRequest  request;

    /** 本次调用的响应。 */
    private final NettyHttpResponse response;

    /** 导致操作失败的异常。 */
    private final Throwable         throwable;

    /**
     * 构造时保存待处理的请求和本次调用的响应。
     *
     * @param request 待处理的请求
     * @param response 本次调用的响应
     * @param throwable 导致操作失败的异常
     */
    public RestServerSendEvent(NettyHttpRequest request, NettyHttpResponse response, Throwable throwable) {
        this.request = request;
        this.response = response;
        this.throwable = throwable;
    }

    /**
     * 返回待处理的请求。
     *
     * @return {@code NettyHttpRequest} 类型的返回结果
     */
    public NettyHttpRequest getRequest() {
        return request;
    }

    /**
     * 返回本次调用的响应。
     *
     * @return {@code NettyHttpResponse} 类型的返回结果
     */
    public NettyHttpResponse getResponse() {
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
