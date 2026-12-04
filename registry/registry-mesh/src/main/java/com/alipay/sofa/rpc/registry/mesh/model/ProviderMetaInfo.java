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
package com.alipay.sofa.rpc.registry.mesh.model;

import java.util.Map;

/**
 * 描述 Mesh 控制接口交换的数据，字段与发布、撤销或订阅 API 的请求和响应对应。
 * @author bystander
 * @version $Id: ProviderMetaInfo.java, v 0.1 2018年04月03日 11:18 AM bystander Exp $
 */
public class ProviderMetaInfo {

    /** 当前使用的通信协议。 */
    private String              protocol;

    /** 版本标识。 */
    private String              version;

    /** 序列化方式的标识。 */
    private String              serializeType;

    /** 应用名称。 */
    private String              appName;

    /** 配置或调用附带的键值参数。 */
    private Map<String, String> properties;

    /**
     * 返回当前使用的通信协议。
     *
     * @return 文本值
     */
    public String getProtocol() {
        return protocol;
    }

    /**
     * 设置当前使用的通信协议。
     *
     * @param protocol 当前使用的通信协议
     */
    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    /**
     * 返回版本标识。
     *
     * @return 文本值
     */
    public String getVersion() {
        return version;
    }

    /**
     * 设置版本标识。
     *
     * @param version 版本标识
     */
    public void setVersion(String version) {
        this.version = version;
    }

    /**
     * 返回序列化方式的标识。
     *
     * @return 文本值
     */
    public String getSerializeType() {
        return serializeType;
    }

    /**
     * 设置序列化方式的标识。
     *
     * @param serializeType 序列化方式的标识
     */
    public void setSerializeType(String serializeType) {
        this.serializeType = serializeType;
    }

    /**
     * 返回应用名称。
     *
     * @return 文本值
     */
    public String getAppName() {
        return appName;
    }

    /**
     * 设置应用名称。
     *
     * @param appName 应用名称
     */
    public void setAppName(String appName) {
        this.appName = appName;
    }

    /**
     * 返回配置或调用附带的键值参数。
     *
     * @return 键值映射
     */
    public Map<String, String> getProperties() {
        return properties;
    }

    /**
     * 设置配置或调用附带的键值参数。
     *
     * @param properties 配置或调用附带的键值参数
     */
    public void setProperties(Map<String, String> properties) {
        this.properties = properties;
    }

    /**
     * 组装当前对象的文本表示，便于在日志与调试器中查看。
     *
     * @return 文本值
     */
    @Override
    public String toString() {
        final StringBuffer sb = new StringBuffer("ProviderMetaInfo{");
        sb.append("protocol='").append(protocol).append('\'');
        sb.append(", version='").append(version).append('\'');
        sb.append(", serializeType='").append(serializeType).append('\'');
        sb.append(", appName='").append(appName).append('\'');
        sb.append(", properties=").append(properties);
        sb.append('}');
        return sb.toString();
    }
}