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
package com.alipay.sofa.rpc.bootstrap.dubbo;

import com.alipay.sofa.rpc.common.utils.CommonUtils;
import com.alipay.sofa.rpc.config.RegistryConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * 转换 SOFARPC 与 Dubbo 的配置对象，集中处理两套模型的属性差异。
 * @author bystander
 * @version $Id: DubboConvetor.java, v 0.1 2018年12月10日 20:24 bystander Exp $
 */
public class DubboConvertor {

    /**
     * 将处理交给{@link #copyRegistryFields}。
     *
     * @param sofaConfig {@code com.alipay.sofa.rpc.config.AbstractInterfaceConfig} 类型的 {@code sofaConfig}
     * @param dubboConfig {@code org.apache.dubbo.config.AbstractInterfaceConfig} 类型的 {@code dubboConfig}
     */
    public static void copyRegistries(com.alipay.sofa.rpc.config.AbstractInterfaceConfig sofaConfig,
                                      org.apache.dubbo.config.AbstractInterfaceConfig dubboConfig) {
        List<RegistryConfig> registryConfigs = sofaConfig.getRegistry();
        if (CommonUtils.isNotEmpty(registryConfigs)) {
            List<org.apache.dubbo.config.RegistryConfig> dubboRegistryConfigs = new ArrayList<>();
            for (RegistryConfig registryConfig : registryConfigs) {
                // 生成并丢到缓存里
                org.apache.dubbo.config.RegistryConfig dubboRegistryConfig = DubboSingleton.REGISTRY_MAP
                    .get(registryConfig);
                if (dubboRegistryConfig == null) {
                    dubboRegistryConfig = new org.apache.dubbo.config.RegistryConfig();
                    copyRegistryFields(registryConfig, dubboRegistryConfig);
                    org.apache.dubbo.config.RegistryConfig old = DubboSingleton.REGISTRY_MAP.putIfAbsent(
                        registryConfig, dubboRegistryConfig);
                    if (old != null) {
                        dubboRegistryConfig = old;
                    }
                }
                dubboRegistryConfigs.add(dubboRegistryConfig);
            }
            dubboConfig.setRegistries(dubboRegistryConfigs);
        } else {
            com.alibaba.dubbo.config.RegistryConfig dubboRegistryConfig = new com.alibaba.dubbo.config.RegistryConfig();
            dubboRegistryConfig.setAddress(com.alibaba.dubbo.config.RegistryConfig.NO_AVAILABLE);
            dubboConfig.setRegistry(dubboRegistryConfig);
        }
    }

    /**
     * 将注册中心地址、协议及其参数从 SOFA 配置复制到 Dubbo 配置。
     *
     * @param sofaRegistryConfig {@code com.alipay.sofa.rpc.config.RegistryConfig} 类型的 {@code sofaRegistryConfig}
     * @param dubboRegistryConfig {@code org.apache.dubbo.config.RegistryConfig} 类型的 {@code dubboRegistryConfig}
     */
    public static void copyRegistryFields(com.alipay.sofa.rpc.config.RegistryConfig sofaRegistryConfig,
                                          org.apache.dubbo.config.RegistryConfig dubboRegistryConfig) {
        dubboRegistryConfig.setAddress(sofaRegistryConfig.getAddress());
        dubboRegistryConfig.setProtocol(sofaRegistryConfig.getProtocol());
        dubboRegistryConfig.setRegister(sofaRegistryConfig.isRegister());
        dubboRegistryConfig.setSubscribe(sofaRegistryConfig.isSubscribe());
        dubboRegistryConfig.setAddress(sofaRegistryConfig.getAddress());
        dubboRegistryConfig.setTimeout(sofaRegistryConfig.getTimeout());
        dubboRegistryConfig.setId(sofaRegistryConfig.getId());
        dubboRegistryConfig.setParameters(sofaRegistryConfig.getParameters());
    }
}