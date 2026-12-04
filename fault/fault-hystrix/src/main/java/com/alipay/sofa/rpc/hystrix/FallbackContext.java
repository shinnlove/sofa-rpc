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
package com.alipay.sofa.rpc.hystrix;

import com.alipay.sofa.rpc.common.RpcConstants;
import com.alipay.sofa.rpc.core.request.SofaRequest;
import com.alipay.sofa.rpc.core.response.SofaResponse;
import com.alipay.sofa.rpc.filter.FilterInvoker;
import com.netflix.hystrix.HystrixCommand;

/**
 * 连接 Hystrix 的命令配置、失败现场或异步结果与 SOFARPC 调用链。
 *
 * The fallback context
 *
 * @author <a href=mailto:scienjus@gmail.com>ScienJus</a>
 */
public class FallbackContext {

    /**
     * 承接后续调用的执行入口。
     *
     * The invoker
     */
    private FilterInvoker invoker;

    /**
     * 待处理的请求。
     *
     * The request
     */
    private SofaRequest   request;

    /**
     * 本次调用的响应。
     *
     * The response, only {@link RpcConstants#INVOKER_TYPE_SYNC} and {@link SofaResponse#isError()} is true
     */
    private SofaResponse  response;

    /**
     * 本次执行捕获的异常。
     *
     * The exception, from {@link HystrixCommand#getExecutionException()}
     */
    private Throwable     exception;

    public FallbackContext() {
    }

    /**
     * 构造时保存承接后续调用的执行入口和待处理的请求。
     *
     * @param invoker 承接后续调用的执行入口
     * @param request 待处理的请求
     * @param response 本次调用的响应
     * @param exception 本次执行捕获的异常
     */
    public FallbackContext(FilterInvoker invoker, SofaRequest request, SofaResponse response, Throwable exception) {
        this.invoker = invoker;
        this.request = request;
        this.response = response;
        this.exception = exception;
    }

    /**
     * 从当前实现或代理中取得相应的调用器。
     *
     * @return {@code FilterInvoker} 类型的返回结果
     */
    public FilterInvoker getInvoker() {
        return invoker;
    }

    /**
     * 设置承接后续调用的执行入口。
     *
     * @param invoker 承接后续调用的执行入口
     */
    public void setInvoker(FilterInvoker invoker) {
        this.invoker = invoker;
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
     * 设置待处理的请求。
     *
     * @param request 待处理的请求
     */
    public void setRequest(SofaRequest request) {
        this.request = request;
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
     * 设置本次调用的响应。
     *
     * @param response 本次调用的响应
     */
    public void setResponse(SofaResponse response) {
        this.response = response;
    }

    /**
     * 返回本次执行捕获的异常。
     *
     * @return 异常原因
     */
    public Throwable getException() {
        return exception;
    }

    /**
     * 设置本次执行捕获的异常。
     *
     * @param exception 本次执行捕获的异常
     */
    public void setException(Throwable exception) {
        this.exception = exception;
    }
}