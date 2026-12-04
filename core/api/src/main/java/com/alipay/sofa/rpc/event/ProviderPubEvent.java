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

/**
 * 记录服务订阅或发布发生时的配置，供进程内事件订阅者观察。
 * @author <a href=mailto:leizhiyuan@gmail.com>leizhiyuan</a>
 */
public class ProviderPubEvent implements Event {

    /** 待发布服务的接口、实现与发布配置。 */
    private ProviderConfig providerConfig;

    /**
     * 构造时保存待发布服务的接口、实现与发布配置。
     *
     * @param providerConfig 待发布服务的接口、实现与发布配置
     */
    public ProviderPubEvent(ProviderConfig providerConfig) {
        this.providerConfig = providerConfig;
    }

    /**
     * 返回待发布服务的接口、实现与发布配置。
     *
     * @return {@code ProviderConfig} 类型的返回结果
     */
    public ProviderConfig getProviderConfig() {
        return providerConfig;
    }
}