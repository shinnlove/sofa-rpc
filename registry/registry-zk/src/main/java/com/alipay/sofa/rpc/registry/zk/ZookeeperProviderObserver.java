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
package com.alipay.sofa.rpc.registry.zk;

import com.alipay.sofa.rpc.client.ProviderGroup;
import com.alipay.sofa.rpc.client.ProviderInfo;
import com.alipay.sofa.rpc.codec.common.StringSerializer;
import com.alipay.sofa.rpc.common.utils.CommonUtils;
import com.alipay.sofa.rpc.config.ConsumerConfig;
import com.alipay.sofa.rpc.listener.ProviderInfoListener;
import com.alipay.sofa.rpc.log.Logger;
import com.alipay.sofa.rpc.log.LoggerFactory;
import com.alipay.sofa.rpc.registry.utils.RegistryUtils;
import org.apache.curator.framework.recipes.cache.ChildData;

import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 把 ZooKeeper 子节点数据转换为 ProviderGroup，再按 ConsumerConfig 通知已登记的地址监听器。
 * 实现入口见{@link #notifyListeners}、{@link #updateProvider}。
 *
 * ZookeeperObserver for provider node.
 *
 * @author <a href=mailto:zhanggeng.zg@antfin.com>GengZhang</a>
 */
public class ZookeeperProviderObserver {

    /**
     * slf4j Logger for this class
     */
    private final static Logger                                       LOGGER              = LoggerFactory
                                                                                              .getLogger(ZookeeperProviderObserver.class);

    /**
     * 按消费方配置保存地址监听器，节点集合变化时通知对应引用。
     *
     * * The Provider add listener map.
     */
    private ConcurrentMap<ConsumerConfig, List<ProviderInfoListener>> providerListenerMap = new ConcurrentHashMap<ConsumerConfig, List<ProviderInfoListener>>();

    /**
     * 调整当前订阅对应的地址监听器，使后续变更通知发送到正确的消费者。
     *
     * Add provider listener.
     *
     * @param consumerConfig the consumer config
     * @param listener       the listener
     */
    public void addProviderListener(ConsumerConfig consumerConfig, ProviderInfoListener listener) {
        if (listener != null) {
            RegistryUtils.initOrAddList(providerListenerMap, consumerConfig, listener);
        }
    }

    /**
     * 调整当前订阅对应的地址监听器，使后续变更通知发送到正确的消费者。
     *
     * Remove provider listener.
     *
     * @param consumerConfig the consumer config
     */
    public void removeProviderListener(ConsumerConfig consumerConfig) {
        providerListenerMap.remove(consumerConfig);
    }

    /**
     * 将处理交给{@link #notifyListeners}。
     *
     * Update Provider
     *
     * @param config       ConsumerConfig
     * @param providerPath Provider path of zookeeper
     * @param data         Event data
     * @param currentData  provider data list
     * @throws UnsupportedEncodingException decode error
     */
    public void updateProvider(ConsumerConfig config, String providerPath, ChildData data, List<ChildData> currentData)
        throws UnsupportedEncodingException {
        if (LOGGER.isInfoEnabled(config.getAppName())) {
            LOGGER.infoWithApp(config.getAppName(),
                "Receive update provider: path=[" + data.getPath() + "]" + ", data=[" +
                    StringSerializer.decode(data.getData()) + "]" + ", stat=[" + data.getStat() + "]" + ", list=[" +
                    currentData.size() + "]");
        }
        notifyListeners(config, providerPath, currentData, false);
    }

    /**
     * 处理子节点消失，重新将剩余的可见地址反馈给订阅者。
     *
     * Remove Provider
     *
     * @param config       ConsumerConfig
     * @param providerPath Provider path of zookeeper
     * @param data         Event data
     * @param currentData  provider data list
     * @throws UnsupportedEncodingException decode error
     */
    public void removeProvider(ConsumerConfig config, String providerPath, ChildData data, List<ChildData> currentData)
        throws UnsupportedEncodingException {
        if (LOGGER.isInfoEnabled(config.getAppName())) {
            LOGGER.infoWithApp(config.getAppName(),
                "Receive remove provider: path=[" + data.getPath() + "]" + ", data=[" +
                    StringSerializer.decode(data.getData()) + "]" + ", stat=[" + data.getStat() + "]" + ", list=[" +
                    currentData.size() + "]");
        }
        notifyListeners(config, providerPath, currentData, false);
    }

    /**
     * 处理新增子节点，将 Curator 的当前数据视图交给通知逻辑。
     *
     * Add provider
     *
     * @param config       ConsumerConfig
     * @param providerPath Provider path of zookeeper
     * @param data         Event data
     * @param currentData  provider data list
     * @throws UnsupportedEncodingException decode error
     */
    public void addProvider(ConsumerConfig config, String providerPath, ChildData data, List<ChildData> currentData)
        throws UnsupportedEncodingException {
        if (LOGGER.isInfoEnabled(config.getAppName())) {
            LOGGER.infoWithApp(config.getAppName(),
                "Receive add provider: path=[" + data.getPath() + "]" + ", data=[" +
                    StringSerializer.decode(data.getData()) + "]" + ", stat=[" + data.getStat() + "]" + ", list=[" +
                    currentData.size() + "]");
        }
        notifyListeners(config, providerPath, currentData, true);
    }

    /**
     * 将当前子节点集合转换为提供方视图，再选取该消费配置的监听器通知。
     *
     * @param config 当前对象使用的配置
     * @param providerPath 文本值
     * @param currentData 列表
     * @param add 布尔值
     * @throws UnsupportedEncodingException 字符编码不可用
     */
    private void notifyListeners(ConsumerConfig config, String providerPath, List<ChildData> currentData, boolean add)
        throws UnsupportedEncodingException {
        List<ProviderInfoListener> providerInfoListeners = providerListenerMap.get(config);
        if (CommonUtils.isNotEmpty(providerInfoListeners)) {
            List<ProviderInfo> providerInfos = ZookeeperRegistryHelper.convertUrlsToProviders(providerPath,
                currentData);
            List<ProviderInfo> providerInfosForProtocol = RegistryUtils.matchProviderInfos(config, providerInfos);
            for (ProviderInfoListener listener : providerInfoListeners) {
                if (add) {
                    listener.addProvider(new ProviderGroup(providerInfosForProtocol));
                } else {
                    listener.updateProviders(new ProviderGroup(providerInfosForProtocol));
                }
            }
        }
    }
}
