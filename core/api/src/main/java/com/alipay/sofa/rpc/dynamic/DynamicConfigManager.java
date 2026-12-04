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
package com.alipay.sofa.rpc.dynamic;

import com.alipay.sofa.rpc.auth.AuthRuleGroup;
import com.alipay.sofa.rpc.common.utils.StringUtils;
import com.alipay.sofa.rpc.ext.Extensible;
import com.alipay.sofa.rpc.listener.ConfigListener;

/**
 * 定义动态配置源的初始化和查询接口，供 Apollo、Nacos、ZooKeeper 等适配器实现。
 * @author bystander
 * @version : DynamicManager.java, v 0.1 2019年04月12日 11:35 bystander Exp $
 */
@Extensible(singleton = true)
public abstract class DynamicConfigManager {

    /** 应用名称。 */
    private String     appName;

    /** 携带动态参数的地址。 */
    private DynamicUrl dynamicUrl;

    /**
     * 构造时保存应用名称。
     *
     * @param appName 应用名称
     */
    protected DynamicConfigManager(String appName) {
        this.appName = appName;
    }

    /**
     * 构造时保存应用名称。
     *
     * @param appName 应用名称
     * @param configCenterAddress 文本值
     */
    protected DynamicConfigManager(String appName, String configCenterAddress) {
        this.appName = appName;
        if (StringUtils.isNotBlank(configCenterAddress)) {
            this.dynamicUrl = new DynamicUrl(configCenterAddress);
        }
    }

    /**
     * 返回应用名称。
     *
     * @return 文本值
     */
    protected String getAppName() {
        return appName;
    }

    /**
     * 返回携带动态参数的地址。
     *
     * @return {@code DynamicUrl} 类型的返回结果
     */
    protected DynamicUrl getDynamicUrl() {
        return dynamicUrl;
    }

    /**
     * 初始化接口级动态配置，使后续调用可按服务取到对应配置值。
     *
     * Init service's governance related configuration.
     * Such as auth rules、lb rules
     *
     * @param service target service
     */
    public abstract void initServiceConfiguration(String service);

    /**
     * 初始化接口级动态配置，使后续调用可按服务取到对应配置值。
     *
     * Init service's governance related configuration.
     * Such as auth rules、lb rules
     *
     * @param service  target service
     * @param listener config listener
     */
    public void initServiceConfiguration(String service, ConfigListener listener) {
    }

    /**
     * 按服务名称和配置键查询指定一侧的接口级动态参数。
     *
     * Get provider service related property.
     *
     * @param service target service
     * @param key     property key
     * @return property value
     */
    public abstract String getProviderServiceProperty(String service, String key);

    /**
     * 按服务名称和配置键查询指定一侧的接口级动态参数。
     *
     * Get consumer service related property.
     *
     * @param service target service
     * @param key     property key
     * @return property value
     */
    public abstract String getConsumerServiceProperty(String service, String key);

    /**
     * 按服务与方法定位动态参数，使方法配置可以细于接口配置。
     *
     * Get provider method related property.
     *
     * @param service target service
     * @param method  target method
     * @param key     property key
     * @return property value
     */
    public abstract String getProviderMethodProperty(String service, String method, String key);

    /**
     * 按服务与方法定位动态参数，使方法配置可以细于接口配置。
     *
     * Get consumer method related property.
     *
     * @param service target service
     * @param method  target method
     * @param key     property key
     * @return property value
     */
    public abstract String getConsumerMethodProperty(String service, String method, String key);

    /**
     * 取得该服务的授权规则供后续判断。
     *
     * Get service's auth rules.
     *
     * @param service target service
     * @return auth rules
     */
    public abstract AuthRuleGroup getServiceAuthRule(String service);

    /**
     * 维护当前组件的监听关系，供对应变化发生时通知。
     *
     * Add config listener.
     *
     * @param key      config key
     * @param listener config listener
     */
    public void addListener(String key, ConfigListener listener) {
    }

}