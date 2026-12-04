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

import com.alipay.sofa.rpc.client.ProviderInfo;
import com.alipay.sofa.rpc.common.RpcConstants;
import com.alipay.sofa.rpc.config.ConsumerConfig;
import com.alipay.sofa.rpc.context.RpcInvokeContext;
import com.alipay.sofa.rpc.context.RpcRuntimeContext;
import com.alipay.sofa.rpc.core.request.SofaRequest;
import com.alipay.sofa.rpc.core.response.SofaResponse;

/**
 * 携带客户端在类名所示调用阶段的现场，供事件订阅者提取链路与耗时信息。
 *
 * ClientAsyncReceiveEvent
 *
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 */
public class ClientAsyncReceiveEvent implements Event {

    /** 当前服务引用的消费者配置。 */
    private final ConsumerConfig consumerConfig;

    /** 候选或已经选中的提供方实例。 */
    private final ProviderInfo   providerInfo;

    /** 待处理的请求。 */
    private final SofaRequest    request;

    /** 本次调用的响应。 */
    private final SofaResponse   response;

    /** 导致操作失败的异常。 */
    private final Throwable      throwable;

    /**
     * 构造时保存当前服务引用的消费者配置和候选或已经选中的提供方实例。
     *
     * @param consumerConfig 当前服务引用的消费者配置
     * @param providerInfo 候选或已经选中的提供方实例
     * @param request 待处理的请求
     * @param response 本次调用的响应
     * @param throwable 导致操作失败的异常
     */
    public ClientAsyncReceiveEvent(ConsumerConfig consumerConfig, ProviderInfo providerInfo,
                                   SofaRequest request, SofaResponse response, Throwable throwable) {
        this.consumerConfig = consumerConfig;
        this.providerInfo = providerInfo;
        this.request = request;
        this.response = response;
        this.throwable = throwable;
        // C2:The time when the client receives the request.
        RpcInvokeContext.getContext().put(RpcConstants.INTERNAL_KEY_CLIENT_RECEIVE_TIME_MICRO, RpcRuntimeContext.now());
    }

    /**
     * 返回当前服务引用的消费者配置。
     *
     * @return {@code ConsumerConfig} 类型的返回结果
     */
    public ConsumerConfig getConsumerConfig() {
        return consumerConfig;
    }

    /**
     * 返回候选或已经选中的提供方实例。
     *
     * @return 本次选中的提供方信息
     */
    public ProviderInfo getProviderInfo() {
        return providerInfo;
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
