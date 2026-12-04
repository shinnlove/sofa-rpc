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
package com.alipay.sofa.rpc.client.aft;

import com.alipay.sofa.rpc.client.ProviderInfo;
import com.alipay.sofa.rpc.client.ProviderInfoAttrs;
import com.alipay.sofa.rpc.common.RpcConfigs;
import com.alipay.sofa.rpc.common.RpcOptions;
import com.alipay.sofa.rpc.common.utils.CommonUtils;
import com.alipay.sofa.rpc.config.ConsumerConfig;

/**
 * 按服务和提供方维度组织调用统计，为窗口内的异常率计算提供输入。
 *
 * 调用统计维度
 *
 * @author <a href="mailto:lw111072@antfin.com">liangen</a>
 */
public class InvocationStatDimension {

    /**
     * 候选或已经选中的提供方实例。
     *
     * One provider of service reference
     */
    private final ProviderInfo   providerInfo;

    /**
     * 当前服务引用的消费者配置。
     *
     * Config of service reference
     */
    private final ConsumerConfig consumerConfig;

    /**
     * 标识当前统计维度的信息。
     *
     * cache value: dimensionKey
     */
    private transient String     dimensionKey;

    /**
     * 节点在调节前的原始权重。
     *
     * cache value : originWeight
     */
    private transient Integer    originWeight;

    /**
     * 构造时保存候选或已经选中的提供方实例和当前服务引用的消费者配置。
     *
     * Instantiates a new Invocation stat dimension.
     *
     * @param providerInfo   the provider info
     * @param consumerConfig the consumer config
     */
    public InvocationStatDimension(ProviderInfo providerInfo, ConsumerConfig consumerConfig) {
        this.providerInfo = providerInfo;
        this.consumerConfig = consumerConfig;
    }

    /**
     * 返回当前服务引用的消费者配置。
     *
     * Gets consumer config.
     *
     * @return the consumer config
     */
    public ConsumerConfig getConsumerConfig() {
        return consumerConfig;
    }

    /**
     * 返回候选或已经选中的提供方实例。
     *
     * Gets provider info.
     *
     * @return the provider info
     */
    public ProviderInfo getProviderInfo() {
        return providerInfo;
    }

    /**
     * 返回应用名称。
     *
     * Gets app name.
     *
     * @return the app name
     */
    public String getAppName() {
        return consumerConfig.getAppName();
    }

    /**
     * 返回当前服务标识或服务对象。
     *
     * Gets service.
     *
     * @return the service
     */
    public String getService() {
        return consumerConfig.getInterfaceId();
    }

    /**
     * 返回主机名或 IP 地址。
     *
     * Gets ip.
     *
     * @return the ip
     */
    public String getIp() {
        return providerInfo.getHost();
    }

    /**
     * Gets origin weight.
     *
     * @return the origin weight
     */
    public int getOriginWeight() {
        if (originWeight == null) {
            if (providerInfo == null) {
                originWeight = RpcConfigs.getIntValue(RpcOptions.PROVIDER_WEIGHT);
            } else {
                originWeight = CommonUtils.parseInt(providerInfo.getStaticAttr(ProviderInfoAttrs.ATTR_WEIGHT),
                    RpcConfigs.getIntValue(RpcOptions.PROVIDER_WEIGHT));
            }
        }
        return originWeight;
    }

    /**
     * 返回标识当前统计维度的信息。
     *
     * Gets dimension key.
     *
     * @return the dimension key
     */
    public String getDimensionKey() {
        if (dimensionKey == null) {
            dimensionKey = getAppName() + ":" + getService();
        }
        return dimensionKey;
    }

    @Override
    public String toString() {
        return (consumerConfig != null ? consumerConfig.buildKey() : "") + "#" + providerInfo.toString();
    }

    /**
     * 比较{@code providerInfo}、{@code consumerConfig} 等成员以判断两个对象是否相等。
     *
     * @param o {@code Object} 类型的 {@code o}
     * @return 判断成立时返回 true
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        InvocationStatDimension that = (InvocationStatDimension) o;

        if (providerInfo != null ? !providerInfo.equals(that.providerInfo) : that.providerInfo != null) {
            return false;
        }
        return consumerConfig != null ? consumerConfig.equals(that.consumerConfig) : that.consumerConfig == null;
    }

    /**
     * 为当前对象的相等性约定计算散列值，供基于散列的容器使用。
     *
     * @return 整型值
     */
    @Override
    public int hashCode() {
        int result = providerInfo != null ? providerInfo.hashCode() : 0;
        result = 31 * result + (consumerConfig != null ? consumerConfig.hashCode() : 0);
        return result;
    }
}