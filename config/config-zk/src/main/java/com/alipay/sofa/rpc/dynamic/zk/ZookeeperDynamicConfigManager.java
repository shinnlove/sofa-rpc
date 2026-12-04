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
package com.alipay.sofa.rpc.dynamic.zk;

import com.alipay.sofa.common.config.SofaConfigs;
import com.alipay.sofa.rpc.auth.AuthRuleGroup;
import com.alipay.sofa.rpc.common.RpcConstants;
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
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.framework.recipes.cache.*;
import org.apache.curator.retry.ExponentialBackoffRetry;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArraySet;

import static com.alipay.sofa.common.config.SofaConfigs.getOrDefault;
import static com.alipay.sofa.rpc.common.utils.StringUtils.CONTEXT_SEP;

/**
 * 从相应的动态配置源接入服务级及请求级配置，并将变化交给框架。
 * 具体处理见{@link #addListener}、{@link #createTargetListener}。
 * @author Narziss
 * @version ZookeeperDynamicConfigManager.java, v 0.1 2024年07月20日 09:23 Narziss
 */

@Extension(value = "zookeeper", override = true)
public class ZookeeperDynamicConfigManager extends DynamicConfigManager {

    private final static Logger LOGGER = LoggerFactory
            .getLogger(ZookeeperDynamicConfigManager.class);

    /** 执行注册与监听操作的 Curator 客户端。 */
    private final CuratorFramework zkClient;

    /** 注册数据在 ZooKeeper 中的根路径。 */
    private final String rootPath;
    private final ConcurrentMap<String, ZookeeperConfigListener> watchListenerMap = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, String> configMap = new ConcurrentHashMap<>();

    /**
     * 从动态配置源参数准备 Curator 客户端，供后续监听服务与方法参数变化。
     *
     * @param appName 应用名称
     */
    protected ZookeeperDynamicConfigManager(String appName) {
        super(appName, SofaConfigs.getOrCustomDefault(DynamicConfigKeys.CONFIG_CENTER_ADDRESS, "zookeeper://127.0.0.1:2181"));
        rootPath = CONTEXT_SEP + DynamicConfigKeys.CONFIG_NODE + CONTEXT_SEP + appName;
        zkClient = CuratorFrameworkFactory.builder()
                .connectString(getDynamicUrl().getAddress())
                .retryPolicy(new ExponentialBackoffRetry(1000, 3))
                .namespace(DynamicConfigKeys.DEFAULT_NAMESPACE)
                .build();
        zkClient.start();

        if (!getOrDefault(DynamicConfigKeys.DYNAMIC_REFRESH_ENABLE)) {
            PathChildrenCache cache = new PathChildrenCache(zkClient, rootPath, true);
            cache.getListenable().addListener(new PathChildrenCacheListener() {
                @Override
                public void childEvent(CuratorFramework client, PathChildrenCacheEvent event) throws Exception {
                    switch (event.getType()) {
                        case CHILD_ADDED:
                        case CHILD_UPDATED:
                            String key = event.getData().getPath().substring(rootPath.length() + 1);
                            String value = new String(event.getData().getData());
                            configMap.put(key, value);
                            LOGGER.info("Receive zookeeper event: " + "type=[" + event.getType() + "] key=[" + key + "] value=[" + value + "]");
                            break;
                        case CHILD_REMOVED:
                            key = event.getData().getPath().substring(rootPath.length() + 1);
                            configMap.remove(key);
                            LOGGER.info("Receive zookeeper event: " + "type=[" + event.getType() + "] key=[" + key + "]");
                            break;
                        default:
                            break;
                    }
                }
            });
            try {
                cache.start(PathChildrenCache.StartMode.BUILD_INITIAL_CACHE);
            } catch (Exception e) {
                LOGGER.error("setupPathChildrenCache error", e);
            }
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
            String path = rootPath + CONTEXT_SEP + service;
            if (zkClient.checkExists().forPath(path) != null) {
                byte[] bytes = zkClient.getData().forPath(rootPath + CONTEXT_SEP + service);
                String rawConfig = new String(bytes, RpcConstants.DEFAULT_CHARSET);
                if (!StringUtils.isEmpty(rawConfig)) {
                    listener.process(new ConfigChangedEvent(service, rawConfig));
                }
            }
        } catch (Exception e) {
            LOGGER.error("Failed to init service configuration for service: " + service, e);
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
            String configValue = configMap.get(DynamicConfigKeyHelper.buildProviderServiceProKey(service, key));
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
            String configValue = configMap.get(DynamicConfigKeyHelper.buildConsumerServiceProKey(service, key));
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
            String configValue = configMap.get(DynamicConfigKeyHelper.buildProviderMethodProKey(service, method, key));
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
            String configValue = configMap.get(DynamicConfigKeyHelper.buildConsumerMethodProKey(service, method, key));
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
        String pathKey = rootPath + CONTEXT_SEP + key;

        ZookeeperConfigListener zookeeperConfigListener = watchListenerMap.computeIfAbsent(
                key, k -> createTargetListener(pathKey));

        zookeeperConfigListener.addListener(listener);
    }

    private ZookeeperConfigListener createTargetListener(String pathKey) {
        ZookeeperConfigListener configListener = new ZookeeperConfigListener(pathKey);
        return configListener;
    }

    public class ZookeeperConfigListener implements NodeCacheListener {

        private final String pathKey;
        private final Set<ConfigListener> listeners = new CopyOnWriteArraySet<>();
        private final NodeCache nodeCache;

        /**
         * 将 {@code pathKey}、{@code nodeCache} 保存在本实例中，供后续操作复用。
         *
         * @param pathKey 文本值
         */
        public ZookeeperConfigListener(String pathKey) {
            this.pathKey = pathKey;
            this.nodeCache = new NodeCache(zkClient, pathKey);
            nodeCache.getListenable().addListener(this);
            try {
                nodeCache.start();
            } catch (Exception e) {
                LOGGER.error("Failed to add listener for path:{}", pathKey, e);
            }
        }

        /**
         * 维护当前组件的监听关系，供对应变化发生时通知。
         *
         * @param configListener {@code ConfigListener} 类型的 {@code configListener}
         */
        public void addListener(ConfigListener configListener) {
            listeners.add(configListener);
        }

        @Override
        public void nodeChanged() throws Exception {
            ChildData childData = nodeCache.getCurrentData();
            String content = null;
            ConfigChangeType changeType;
            if (childData == null) {
                changeType = ConfigChangeType.DELETED;

            } else if (childData.getStat().getVersion() == 0) {
                content = new String(childData.getData(), RpcConstants.DEFAULT_CHARSET);
                changeType = ConfigChangeType.ADDED;
            } else {
                content = new String(childData.getData(), RpcConstants.DEFAULT_CHARSET);
                changeType = ConfigChangeType.MODIFIED;
            }
            ConfigChangedEvent configChangeEvent = new ConfigChangedEvent(pathKey, (String) content, changeType);
            listeners.forEach(listener -> listener.process(configChangeEvent));

        }
    }


}