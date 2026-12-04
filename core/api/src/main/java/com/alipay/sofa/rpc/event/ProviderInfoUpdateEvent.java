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

import com.alipay.sofa.rpc.client.ProviderGroup;
import com.alipay.sofa.rpc.config.ConsumerConfig;

/**
 * 携带提供方地址集合变化的内容，订阅方可据事件类型区分增删与快照替换。
 *
 * ProviderInfoUpdateEvent
 *
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 */
public class ProviderInfoUpdateEvent implements Event {
    /** 当前服务引用的消费者配置。 */
    private final ConsumerConfig consumerConfig;
    private final ProviderGroup  oldProviderGroup;
    private final ProviderGroup  newProviderGroup;

    /**
     * 构造时保存当前服务引用的消费者配置。
     *
     * @param consumerConfig 当前服务引用的消费者配置
     * @param oldProviderGroup {@code ProviderGroup} 类型的 {@code oldProviderGroup}
     * @param newProviderGroup {@code ProviderGroup} 类型的 {@code newProviderGroup}
     */
    public ProviderInfoUpdateEvent(ConsumerConfig consumerConfig, ProviderGroup oldProviderGroup,
                                   ProviderGroup newProviderGroup) {
        this.consumerConfig = consumerConfig;
        this.oldProviderGroup = oldProviderGroup;
        this.newProviderGroup = newProviderGroup;
    }

    /**
     * 返回当前服务引用的消费者配置。
     *
     * @return {@code ConsumerConfig} 类型的返回结果
     */
    public ConsumerConfig getConsumerConfig() {
        return consumerConfig;
    }

    public ProviderGroup getOldProviderGroup() {
        return oldProviderGroup;
    }

    public ProviderGroup getNewProviderGroup() {
        return newProviderGroup;
    }
}
