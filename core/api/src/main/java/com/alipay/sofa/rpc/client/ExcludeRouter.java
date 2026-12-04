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
package com.alipay.sofa.rpc.client;

import com.alipay.sofa.rpc.core.request.SofaRequest;

import java.util.List;

/**
 * 标记需要从路由链排除的路由配置，供组装阶段识别。
 *
 * It means this router of "excludeName" is exclude.
 *
 * @author <a href=mailto:zhanggeng.zg@antfin.com>GengZhang</a>
 */
public class ExcludeRouter extends Router {

    /**
     * 要排除的过滤器 -*和 -default表示不加载默认过滤器
     */
    private final String excludeName;

    /**
     * 构造时保存要排除的过滤器 -*和 -default表示不加载默认过滤器。
     *
     * @param excludeName 文本值
     */
    public ExcludeRouter(String excludeName) {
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
     * @param request 待处理的请求
     * @param providerInfos 当前步骤使用的提供方列表
     * @return 列表
     * @see com.alipay.sofa.rpc.client.Router#route
     */
    @Override
    public List<ProviderInfo> route(SofaRequest request, List<ProviderInfo> providerInfos) {
        throw new UnsupportedOperationException();
    }
}