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
package com.alipay.sofa.rpc.dynamic.nacos;

import com.alibaba.nacos.api.PropertyKeyConst;
import com.alibaba.nacos.api.config.listener.AbstractSharedListener;
import com.alipay.sofa.common.config.SofaConfigs;
import com.alipay.sofa.rpc.auth.AuthRuleGroup;
import com.alipay.sofa.rpc.common.utils.StringUtils;
import com.alipay.sofa.rpc.dynamic.ConfigChangeType;
import com.alipay.sofa.rpc.dynamic.ConfigChangedEvent;
import com.alipay.sofa.rpc.dynamic.DynamicConfigKeyHelper;
import com.alipay.sofa.rpc.dynamic.DynamicConfigKeys;
import com.alipay.sofa.rpc.dynamic.DynamicConfigManager;
import com.alipay.sofa.rpc.dynamic.DynamicHelper;
import com.alipay.sofa.rpc.ext.Extension;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.config.ConfigFactory;
import com.alipay.sofa.rpc.listener.ConfigListener;
import com.alipay.sofa.rpc.log.Logger;
import com.alipay.sofa.rpc.log.LoggerFactory;

import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArraySet;
/**
 * 从相应的动态配置源接入服务级及请求级配置，并将变化交给框架。
 * 具体处理见{@link #addListener}、{@link #createTargetListener}。
 * @author Narziss
 * @version NaocsDynamicConfigManager.java, v 0.1 2024年07月26日 09:37 Narziss
 */

@Extension(value = "nacos", override = true)
public class NacosDynamicConfigManager extends DynamicConfigManager {

    private final static Logger LOGGER = LoggerFactory.getLogger(NacosDynamicConfigManager.class);

    private static final long DEFAULT_TIMEOUT = 5000;

    /** 实例所属分组。 */
    private final String group;

    private final ConcurrentMap<String, NacosConfigListener> watchListenerMap = new ConcurrentHashMap<>();

    private ConfigService configService;

    /**
     * 构造时建立 {@code Properties} 实例，作为本组件的初始化步骤。
     *
     * @param appName 应用名称
     */
    protected NacosDynamicConfigManager(String appName) {
        super(appName, SofaConfigs.getOrCustomDefault(DynamicConfigKeys.CONFIG_CENTER_ADDRESS, "nacos://127.0.0.1:8848"));
        group = appName;
        Properties nacosConfig = new Properties();
        nacosConfig.put(PropertyKeyConst.SERVER_ADDR, getDynamicUrl().getAddress());
        nacosConfig.putAll(getDynamicUrl().getParams());
        try {
            configService = ConfigFactory.createConfigService(nacosConfig);
        } catch (Exception e) {
            LOGGER.error("Failed to create ConfigService", e);
        }
    }

    /**
     * 该实现保留此回调入口，调用后直接返回。
     *
     * @param service 当前服务标识或服务对象
     * @see com.alipay.sofa.rpc.dynamic.DynamicConfigManager#initServiceConfiguration(String)
     */
    @Override
    public void initServiceConfiguration(String service) {
        // TODO 暂不支持
    }

    /**
     * 初始化接口级动态配置，使后续调用可按服务取到对应配置值。
     *
     * @param service 当前服务标识或服务对象
     * @param listener 接收变化的监听器
     * @see com.alipay.sofa.rpc.dynamic.DynamicConfigManager#initServiceConfiguration(String, com.alipay.sofa.rpc.listener.ConfigListener)
     */
    @Override
    public void initServiceConfiguration(String service, ConfigListener listener) {
        try {
            String rawConfig = configService.getConfig(service, group, DEFAULT_TIMEOUT);
            if (!StringUtils.isEmpty(rawConfig)) {
                listener.process(new ConfigChangedEvent(service, rawConfig));
            }
        } catch (Exception e) {
            LOGGER.error("Failed to getConfig for key:{}, group:{}", service, group, e);
        }
    }

    /**
     * 按服务名称和配置键查询指定一侧的接口级动态参数。
     *
     * @param service 当前服务标识或服务对象
     * @param key 当前操作所用的键或值
     * @return 文本值
     * @see com.alipay.sofa.rpc.dynamic.DynamicConfigManager#getProviderServiceProperty
     */
    @Override
    public String getProviderServiceProperty(String service, String key) {
        try {
            String configValue = configService.getConfig(
                    DynamicConfigKeyHelper.buildProviderServiceProKey(service, key),
                    group, DEFAULT_TIMEOUT);
            return configValue != null ? configValue : DynamicHelper.DEFAULT_DYNAMIC_VALUE;
        } catch (Exception e) {
            return DynamicHelper.DEFAULT_DYNAMIC_VALUE;
        }
    }

    /**
     * 按服务名称和配置键查询指定一侧的接口级动态参数。
     *
     * @param service 当前服务标识或服务对象
     * @param key 当前操作所用的键或值
     * @return 文本值
     * @see com.alipay.sofa.rpc.dynamic.DynamicConfigManager#getConsumerServiceProperty
     */
    @Override
    public String getConsumerServiceProperty(String service, String key) {
        try {
            String configValue = configService.getConfig(
                    DynamicConfigKeyHelper.buildConsumerServiceProKey(service, key),
                    group, DEFAULT_TIMEOUT);
            return configValue != null ? configValue : DynamicHelper.DEFAULT_DYNAMIC_VALUE;
        } catch (Exception e) {
            return DynamicHelper.DEFAULT_DYNAMIC_VALUE;
        }
    }

    /**
     * 按服务与方法定位动态参数，使方法配置可以细于接口配置。
     *
     * @param service 当前服务标识或服务对象
     * @param method 业务方法名
     * @param key 当前操作所用的键或值
     * @return 文本值
     * @see com.alipay.sofa.rpc.dynamic.DynamicConfigManager#getProviderMethodProperty
     */
    @Override
    public String getProviderMethodProperty(String service, String method, String key) {
        try {
            String configValue = configService.getConfig(
                    DynamicConfigKeyHelper.buildProviderMethodProKey(service, method, key),
                    group, DEFAULT_TIMEOUT);
            return configValue != null ? configValue : DynamicHelper.DEFAULT_DYNAMIC_VALUE;
        } catch (Exception e) {
            return DynamicHelper.DEFAULT_DYNAMIC_VALUE;
        }
    }

    /**
     * 按服务与方法定位动态参数，使方法配置可以细于接口配置。
     *
     * @param service 当前服务标识或服务对象
     * @param method 业务方法名
     * @param key 当前操作所用的键或值
     * @return 文本值
     * @see com.alipay.sofa.rpc.dynamic.DynamicConfigManager#getConsumerMethodProperty
     */
    @Override
    public String getConsumerMethodProperty(String service, String method, String key) {
        try {
            String configValue = configService.getConfig(
                    DynamicConfigKeyHelper.buildConsumerMethodProKey(service, method, key),
                    group, DEFAULT_TIMEOUT);
            return configValue != null ? configValue : DynamicHelper.DEFAULT_DYNAMIC_VALUE;
        } catch (Exception e) {
            return DynamicHelper.DEFAULT_DYNAMIC_VALUE;
        }
    }

    /**
     * 取得该服务的授权规则供后续判断。
     *
     * @param service 当前服务标识或服务对象
     * @return {@code AuthRuleGroup} 类型的返回结果
     * @see com.alipay.sofa.rpc.dynamic.DynamicConfigManager#getServiceAuthRule
     */
    @Override
    public AuthRuleGroup getServiceAuthRule(String service) {
        //TODO 暂不支持
        return null;
    }

    /**
     * 维护当前组件的监听关系，供对应变化发生时通知。
     *
     * @param key 当前操作所用的键或值
     * @param listener 接收变化的监听器
     * @see com.alipay.sofa.rpc.dynamic.DynamicConfigManager#addListener
     */
    @Override
    public void addListener(String key, ConfigListener listener) {
        NacosConfigListener nacosConfigListener = watchListenerMap.computeIfAbsent(
                key, k -> createTargetListener(key));
        nacosConfigListener.addListener(listener);
        try {
            configService.addListener(key, group, nacosConfigListener);
        } catch (Exception e) {
            LOGGER.error("Failed to add listener for key:{}, group:{}", key, group, e);
        }
    }

    private NacosConfigListener createTargetListener(String key) {
        NacosConfigListener configListener = new NacosConfigListener();
        configListener.fillContext(key, group);
        return configListener;
    }

    public static class NacosConfigListener extends AbstractSharedListener {

        private final Set<ConfigListener> listeners = new CopyOnWriteArraySet<>();

        /**
         * cache data to store old value
         */
        private final Map<String, String> cacheData = new ConcurrentHashMap<>();

        /**
         * 通过{@code cacheData.remove} 移除相应条目，通过{@code cacheData.put} 写入键值映射。
         *
         * receive config change event
         *
         * @param dataId     data ID
         * @param group      group
         * @param configInfo content
         */
        @Override
        public void innerReceive(String dataId, String group, String configInfo) {
            String oldValue = cacheData.get(dataId);
            ConfigChangedEvent event =
                    new ConfigChangedEvent(dataId, configInfo, getChangeType(configInfo, oldValue));
            if (configInfo == null) {
                cacheData.remove(dataId);
            } else {
                cacheData.put(dataId, configInfo);
            }
            listeners.forEach(listener -> listener.process(event));
        }

        /**
         * 维护当前组件的监听关系，供对应变化发生时通知。
         *
         * @param configListener {@code ConfigListener} 类型的 {@code configListener}
         */
        void addListener(ConfigListener configListener) {

            this.listeners.add(configListener);
        }

        private ConfigChangeType getChangeType(String configInfo, String oldValue) {
            if (StringUtils.isBlank(configInfo)) {
                return ConfigChangeType.DELETED;
            }
            if (StringUtils.isBlank(oldValue)) {
                return ConfigChangeType.ADDED;
            }
            return ConfigChangeType.MODIFIED;
        }
    }
}