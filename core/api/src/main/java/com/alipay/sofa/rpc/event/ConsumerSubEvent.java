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

import com.alipay.sofa.rpc.config.ConsumerConfig;

/**
 * 记录服务订阅或发布发生时的配置，供进程内事件订阅者观察。
 * @author <a href=mailto:leizhiyuan@gmail.com>leizhiyuan</a>
 */
public class ConsumerSubEvent implements Event {

    /** 当前服务引用的消费者配置。 */
    private ConsumerConfig consumerConfig;

    /**
     * 构造时保存当前服务引用的消费者配置。
     *
     * @param consumerConfig 当前服务引用的消费者配置
     */
    public ConsumerSubEvent(ConsumerConfig consumerConfig) {
        this.consumerConfig = consumerConfig;
    }

    /**
     * 返回当前服务引用的消费者配置。
     *
     * @return {@code ConsumerConfig} 类型的返回结果
     */
    public ConsumerConfig getConsumerConfig() {
        return consumerConfig;
    }
}