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

import com.alipay.sofa.rpc.core.exception.SofaRpcException;
import com.alipay.sofa.rpc.core.request.SofaRequest;
import com.alipay.sofa.rpc.core.response.SofaResponse;

/**
 * 参与过滤器或其他扩展的启用与排除配置，组装调用链时读取。 具体处理见{@link #invoke}。
 *
 * The filter of "excludeName" will be exclude.
 *
 * @author <a href=mailto:zhanggeng.zg@antfin.com>GengZhang</a>
 */
public class ExcludeFilter extends Filter {

    /**
     * 要排除的过滤器 -*和 -default表示不加载默认过滤器
     */
    private final String excludeName;

    /**
     * 构造时保存要排除的过滤器 -*和 -default表示不加载默认过滤器。
     *
     * @param excludeName 文本值
     */
    public ExcludeFilter(String excludeName) {
        this.excludeName = excludeName;
    }

    /**
     * 返回要排除的过滤器 -*和 -default表示不加载默认过滤器。
     *
     * @return 文本值
     */
    public String getExcludeName() {
        return excludeName;
    }

    /**
     * 此实现未提供该操作，调用时抛出 UnsupportedOperationException。
     *
     * @param invoker 承接后续调用的执行入口
     * @param request 待处理的请求
     * @return 携带业务结果或错误信息的 RPC 响应
     * @throws SofaRpcException RPC 调用或框架处理失败
     * @see com.alipay.sofa.rpc.filter.Filter#invoke
     */
    @Override
    public SofaResponse invoke(FilterInvoker invoker, SofaRequest request) throws SofaRpcException {
        throw new UnsupportedOperationException();
    }
}