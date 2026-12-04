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
package com.alipay.sofa.rpc.registry.polaris;

import com.alipay.sofa.rpc.client.ProviderGroup;
import com.alipay.sofa.rpc.client.ProviderHelper;
import com.alipay.sofa.rpc.client.ProviderInfo;
import com.alipay.sofa.rpc.listener.ProviderInfoListener;
import com.alipay.sofa.rpc.log.LogCodes;
import com.alipay.sofa.rpc.log.Logger;
import com.alipay.sofa.rpc.log.LoggerFactory;
import com.tencent.polaris.api.core.ConsumerAPI;
import com.tencent.polaris.api.pojo.Instance;
import com.tencent.polaris.api.rpc.GetAllInstancesRequest;
import com.tencent.polaris.api.rpc.InstancesResponse;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static com.alipay.sofa.rpc.registry.utils.RegistryUtils.convertInstanceToUrl;

/**
 * 在北极星的实例发现或配置模型与 RPC 注册订阅接口之间做适配。 具体处理见{@link #watchService}、{@link #init}。
 *
 * observe the providers from polaris and notify the consumers
 *
 * @author <a href=mailto:bner666@gmail.com>ZhangLibin</a>
 */
public class PolarisWatcher {
    private static final Logger        LOGGER = LoggerFactory.getLogger(PolarisWatcher.class);

    private String                     nameSpace;

    /** 供服务索引使用的名称。 */
    private String                     serviceName;

    /** 当前使用的通信协议。 */
    private String                     protocol;

    private InstancesResponse          currentData;

    private ConsumerAPI                consumerAPI;

    /** 配置或调用附带的键值参数。 */
    private PolarisRegistryProperties  properties;

    private List<ProviderInfoListener> listeners;

    private ScheduledExecutorService   watchExecutor;

    /**
     * 构造时保存供服务索引使用的名称和当前使用的通信协议。
     *
     * @param nameSpace 文本值
     * @param serviceName 供服务索引使用的名称
     * @param protocol 当前使用的通信协议
     * @param consumerAPI {@code ConsumerAPI} 类型的 {@code consumerAPI}
     * @param properties 配置或调用附带的键值参数
     */
    public PolarisWatcher(String nameSpace, String serviceName, String protocol, ConsumerAPI consumerAPI, PolarisRegistryProperties properties) {
        this.nameSpace = nameSpace;
        this.serviceName = serviceName;
        this.protocol = protocol;
        this.consumerAPI = consumerAPI;
        this.properties = properties;
        this.listeners = new ArrayList<>();
    }

    /**
     * 将处理交给{@link #currentProviders}。
     */
    private void watchService() {
        try {
            GetAllInstancesRequest getAllInstancesRequest = new GetAllInstancesRequest();
            getAllInstancesRequest.setNamespace(nameSpace);
            getAllInstancesRequest.setService(serviceName);
            Map<String, String> parameters = new HashMap<>();
            parameters.put("protocol", protocol);
            getAllInstancesRequest.setMetadata(parameters);
            InstancesResponse response = consumerAPI.getAllInstance(getAllInstancesRequest);
            this.currentData = response;
            ProviderGroup providerGroup = new ProviderGroup(currentProviders());
            listeners.stream().filter(Objects::nonNull).forEach(l -> l.updateProviders(providerGroup));
        } catch (Exception e) {
            LOGGER.error(LogCodes.getLog(LogCodes.ERROR_WATCH_HEALTH, "Polaris"), e);
        }
    }

    /**
     * 通过{@code providerInfos.add} 追加元素。
     *
     * @return 列表
     */
    public List<ProviderInfo> currentProviders() {
        List<ProviderInfo> providerInfos = new ArrayList<>();
        Instance[] instances = currentData.getInstances();
        for (Instance instance : instances) {
            ProviderInfo providerInfo = ProviderHelper.toProviderInfo(convertInstanceToUrl(instance.getHost(), instance.getPort(), currentData.getMetadata()));
            providerInfos.add(providerInfo);
        }
        return providerInfos;
    }

    /**
     * 向 {@code getAllInstancesRequest} 写入{@code namespace}、当前服务标识或服务对象。
     */
    public void init() {
        GetAllInstancesRequest getAllInstancesRequest = new GetAllInstancesRequest();
        getAllInstancesRequest.setNamespace(nameSpace);
        getAllInstancesRequest.setService(serviceName);
        this.currentData = consumerAPI.getAllInstance(getAllInstancesRequest);
        this.watchExecutor = Executors.newSingleThreadScheduledExecutor();
        this.watchExecutor.scheduleWithFixedDelay(this::watchService, properties.getLookupInterval(), properties.getLookupInterval(), TimeUnit.MILLISECONDS);
    }

    /**
     * 维护当前组件的监听关系，供对应变化发生时通知。
     *
     * @param listener 接收变化的监听器
     */
    public void addListener(ProviderInfoListener listener) {
        listeners.add(listener);
    }

    /**
     * 维护当前组件的监听关系，供对应变化发生时通知。
     *
     * @param listener 接收变化的监听器
     */
    public void removeListener(ProviderInfoListener listener) {
        listeners.remove(listener);
    }

    /**
     * 返回 {@code listeners} 当前包含的元素数量。
     *
     * @return 整型值
     */
    public int getListenerSize() {
        return listeners.size();
    }

    /**
     * 委托 {@code this.watchExecutor.shutdown} 处理。
     */
    public void shutdown() {
        this.watchExecutor.shutdown();
    }
}
