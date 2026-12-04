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

import com.alipay.sofa.rpc.context.BaggageResolver;
import com.alipay.sofa.rpc.context.RpcInvokeContext;
import com.alipay.sofa.rpc.core.exception.SofaRpcException;
import com.alipay.sofa.rpc.core.request.SofaRequest;
import com.alipay.sofa.rpc.core.response.SofaResponse;
import com.alipay.sofa.rpc.ext.Extension;

/**
 * 在服务端取得调用携带的上下文信息，使服务处理期间能读取跨端传递的内容。
 *
 * 服务端数据透传Filter
 *
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 */
@Extension(value = "providerBaggage", order = -11000)
@AutoActive(providerSide = true)
public class ProviderBaggageFilter extends Filter {

    /**
     * 根据当前服务配置判断本扩展是否应进入实际调用链。
     *
     * @param invoker 承接后续调用的执行入口
     * @return 判断成立时返回 true
     * @see com.alipay.sofa.rpc.filter.Filter#needToLoad
     */
    @Override
    public boolean needToLoad(FilterInvoker invoker) {
        return RpcInvokeContext.isBaggageEnable();
    }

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
        SofaResponse response = null;
        try {
            BaggageResolver.pickupFromRequest(RpcInvokeContext.peekContext(), request, true);
            response = invoker.invoke(request);
        } finally {
            if (response != null) {
                BaggageResolver.carryWithResponse(RpcInvokeContext.peekContext(), response);
            }
        }
        return response;
    }
}
