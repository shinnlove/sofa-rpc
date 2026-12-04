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

import java.util.List;

/**
 * 携带提供方地址集合变化的内容，订阅方可据事件类型区分增删与快照替换。
 *
 * ProviderInfoUpdateAllEvent
 *
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 */
public class ProviderInfoUpdateAllEvent implements Event {
    /** 当前服务引用的消费者配置。 */
    private final ConsumerConfig      consumerConfig;
    private final List<ProviderGroup> oldProviderGroups;
    private final List<ProviderGroup> newProviderGroups;

    /**
     * 构造时保存当前服务引用的消费者配置。
     *
     * @param consumerConfig 当前服务引用的消费者配置
     * @param oldProviderGroups 列表
     * @param newProviderGroups 列表
     */
    public ProviderInfoUpdateAllEvent(ConsumerConfig consumerConfig, List<ProviderGroup> oldProviderGroups,
                                      List<ProviderGroup> newProviderGroups) {
        this.consumerConfig = consumerConfig;
        this.oldProviderGroups = oldProviderGroups;
        this.newProviderGroups = newProviderGroups;
    }

    /**
     * 返回当前服务引用的消费者配置。
     *
     * @return {@code ConsumerConfig} 类型的返回结果
     */
    public ConsumerConfig getConsumerConfig() {
        return consumerConfig;
    }

    public List<ProviderGroup> getOldProviderGroups() {
        return oldProviderGroups;
    }

    public List<ProviderGroup> getNewProviderGroups() {
        return newProviderGroups;
    }
}
