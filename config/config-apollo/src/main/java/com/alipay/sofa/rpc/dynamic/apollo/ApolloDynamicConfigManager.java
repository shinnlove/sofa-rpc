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
package com.alipay.sofa.rpc.dynamic.apollo;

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
import com.alipay.sofa.rpc.listener.ConfigListener;
import com.alipay.sofa.rpc.log.Logger;
import com.alipay.sofa.rpc.log.LoggerFactory;
import com.ctrip.framework.apollo.Config;
import com.ctrip.framework.apollo.ConfigChangeListener;
import com.ctrip.framework.apollo.ConfigService;
import com.ctrip.framework.apollo.enums.PropertyChangeType;
import com.ctrip.framework.apollo.model.ConfigChange;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * 从相应的动态配置源接入服务级及请求级配置，并将变化交给框架。 具体处理见{@link #addListener}。
 * @author bystander
 * @version : ApolloDynamicConfigManager.java, v 0.1 2019年06月04日 20:29 bystander Exp $
 * apollo.cluster need to config or not
 * app.id need to config
 */

@Extension(value = "apollo", override = true)
public class ApolloDynamicConfigManager extends DynamicConfigManager {

    private final static Logger LOGGER = LoggerFactory.getLogger(ApolloDynamicConfigManager.class);

    private static final String APOLLO_APPID_KEY = "app.id";

    private static final String APOLLO_ADDR_KEY = "apollo.meta";

    private static final String APOLLO_CLUSTER_KEY = "apollo.cluster";

    private static final String APOLLO_PARAM_APPID_KEY = "appId";

    private static final String APOLLO_PARAM_CLUSTER_KEY = "cluster";

    private static final String APOLLO_PARAM_NAMESPACE_KEY = "namespace";

    private static final String APOLLO_PROTOCOL_PREFIX = "http://";

    private final ConcurrentMap<String, ApolloListener> watchListenerMap = new ConcurrentHashMap<>();

    /** 当前对象使用的配置。 */
    private final Config config;

    /**
     * 用应用名称初始化当前实例。
     *
     * @param appName 应用名称
     */
    protected ApolloDynamicConfigManager(String appName) {
        super(appName, SofaConfigs.getOrCustomDefault(DynamicConfigKeys.CONFIG_CENTER_ADDRESS, ""));
        if (getDynamicUrl() != null) {
            if (StringUtils.isNotBlank(getDynamicUrl().getParam(APOLLO_PARAM_APPID_KEY))) {
                System.setProperty(APOLLO_APPID_KEY, getDynamicUrl().getParam(APOLLO_PARAM_APPID_KEY));
            }
            if (StringUtils.isNotBlank(getDynamicUrl().getAddress())) {
                System.setProperty(APOLLO_ADDR_KEY, APOLLO_PROTOCOL_PREFIX + getDynamicUrl().getAddress());
            }
            if (StringUtils.isNotBlank(getDynamicUrl().getParam(APOLLO_PARAM_CLUSTER_KEY))) {
                System.setProperty(APOLLO_CLUSTER_KEY, getDynamicUrl().getParam(APOLLO_PARAM_CLUSTER_KEY));
            }
            if (StringUtils.isNotBlank(getDynamicUrl().getParam(APOLLO_PARAM_NAMESPACE_KEY))) {
                config = ConfigService.getConfig(getDynamicUrl().getParam(APOLLO_PARAM_NAMESPACE_KEY));
            } else {
                config = ConfigService.getAppConfig();
            }
        } else {
            config = ConfigService.getAppConfig();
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
            String rawConfig = config.getProperty(service, "");
            if (StringUtils.isNotBlank(rawConfig)) {
                listener.process(new ConfigChangedEvent(service, rawConfig));
            }
        } catch (Exception e) {
            LOGGER.error("Init service configuration error", e);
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
        return config.getProperty(DynamicConfigKeyHelper.buildProviderServiceProKey(service, key),
                DynamicHelper.DEFAULT_DYNAMIC_VALUE);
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
        return config.getProperty(DynamicConfigKeyHelper.buildConsumerServiceProKey(service, key),
                DynamicHelper.DEFAULT_DYNAMIC_VALUE);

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
        return config.getProperty(DynamicConfigKeyHelper.buildProviderMethodProKey(service, method, key),
                DynamicHelper.DEFAULT_DYNAMIC_VALUE);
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
        return config.getProperty(DynamicConfigKeyHelper.buildConsumerMethodProKey(service, method, key),
                DynamicHelper.DEFAULT_DYNAMIC_VALUE);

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
        ApolloListener apolloListener = watchListenerMap.computeIfAbsent(key, k -> new ApolloListener());
        apolloListener.addListener(listener);
        config.addChangeListener(apolloListener, Collections.singleton(key));
    }

    public static class ApolloListener implements ConfigChangeListener {

        private final Set<ConfigListener> listeners = new CopyOnWriteArraySet<>();

        /**
         * 接收来自配置源的变更，按最新值更新关联服务的视图。
         *
         * @param changeEvent {@code com.ctrip.framework.apollo.model.ConfigChangeEvent} 类型的 {@code changeEvent}
         */
        @Override
        public void onChange(com.ctrip.framework.apollo.model.ConfigChangeEvent changeEvent) {
            for (String key : changeEvent.changedKeys()) {
                ConfigChange change = changeEvent.getChange(key);
                ConfigChangedEvent event =
                        new ConfigChangedEvent(key, change.getNewValue(), getChangeType(change));
                listeners.forEach(listener -> listener.process(event));
            }
        }

        private ConfigChangeType getChangeType(ConfigChange change) {
            if (change.getChangeType() == PropertyChangeType.DELETED) {
                return ConfigChangeType.DELETED;
            }
            if (change.getChangeType() == PropertyChangeType.ADDED) {
                return ConfigChangeType.ADDED;
            }
            return ConfigChangeType.MODIFIED;
        }

        /**
         * 维护当前组件的监听关系，供对应变化发生时通知。
         *
         * @param configListener {@code ConfigListener} 类型的 {@code configListener}
         */
        void addListener(ConfigListener configListener) {
            this.listeners.add(configListener);
        }
    }
}