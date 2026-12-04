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
package com.alipay.sofa.rpc.filter;

import com.alipay.sofa.common.utils.Ordered;
import com.alipay.sofa.rpc.common.utils.CommonUtils;
import com.alipay.sofa.rpc.context.RpcInvokeContext;
import com.alipay.sofa.rpc.core.exception.SofaRpcException;
import com.alipay.sofa.rpc.core.request.SofaRequest;
import com.alipay.sofa.rpc.core.response.SofaResponse;
import com.alipay.sofa.rpc.ext.Extension;

import java.util.Map;

/**
 * 在过滤器链中处理 Bean 匹配、调用头或异常映射，执行时可读到当前请求及其调用器。 具体处理见{@link #invoke}。
 *
 * Set customHeader to  SofaRequest.requestProps
 *
 * @author zhaowang
 * @version : ConsumerCustomHeaderFilter.java, v 0.1 2021年06月23日 2:05 下午 zhaowang
 */
@AutoActive(consumerSide = true)
@Extension(value = "consumerCustomHeader", order = Ordered.LOWEST_PRECEDENCE)
public class ConsumerCustomHeaderFilter extends Filter {

    /**
     * 通过{@code invoker.invoke} 转交后续调用。
     *
     * @param invoker 承接后续调用的执行入口
     * @param request 待处理的请求
     * @return 携带业务结果或错误信息的 RPC 响应
     * @throws SofaRpcException RPC 调用或框架处理失败
     * @see com.alipay.sofa.rpc.filter.Filter#invoke
     */
    @Override
    public SofaResponse invoke(FilterInvoker invoker, SofaRequest request) throws SofaRpcException {
        RpcInvokeContext context = RpcInvokeContext.getContext();
        try {
            Map customHeader = context.getCustomHeader();
            if (CommonUtils.isNotEmpty(customHeader)) {
                request.addRequestProps(customHeader);
            }
            return invoker.invoke(request);
        } finally {
            context.clearCustomHeader();
        }

    }
}