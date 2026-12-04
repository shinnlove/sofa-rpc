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

import com.alipay.sofa.rpc.config.ProviderConfig;
import com.alipay.sofa.rpc.config.ServerConfig;

/**
 * 表示服务处理器在本地 Server 的登记或撤销，订阅方可追踪发布边界。
 * @author Even
 * @date 2024/4/28 17:19
 */
public class ProviderProcessorUnRegistryEvent implements Event {

    /** 待发布服务的接口、实现与发布配置。 */
    private final ProviderConfig providerConfig;

    /** 监听端点与执行器配置。 */
    private final ServerConfig   serverConfig;

    /**
     * 构造时保存待发布服务的接口、实现与发布配置和监听端点与执行器配置。
     *
     * @param providerConfig 待发布服务的接口、实现与发布配置
     * @param serverConfig 监听端点与执行器配置
     */
    public ProviderProcessorUnRegistryEvent(ProviderConfig providerConfig, ServerConfig serverConfig) {
        this.providerConfig = providerConfig;
        this.serverConfig = serverConfig;
    }

    /**
     * 返回待发布服务的接口、实现与发布配置。
     *
     * @return {@code ProviderConfig} 类型的返回结果
     */
    public ProviderConfig getProviderConfig() {
        return providerConfig;
    }

    /**
     * 返回监听端点与执行器配置。
     *
     * @return {@code ServerConfig} 类型的返回结果
     */
    public ServerConfig getServerConfig() {
        return serverConfig;
    }
}
