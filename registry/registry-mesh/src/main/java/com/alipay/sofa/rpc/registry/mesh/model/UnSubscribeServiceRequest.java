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

/**
 * 描述 Mesh 控制接口交换的数据，字段与发布、撤销或订阅 API 的请求和响应对应。
 * @author bystander
 * @version $Id: PublishServiceRequest.java, v 0.1 2018年04月03日 11:27 AM bystander Exp $
 */
public class UnSubscribeServiceRequest {

    /** 供服务索引使用的名称。 */
    private String serviceName;

    //this should be xxx-pool.alipay.com or  xxx.alipay.com can be null
    /** 调用指定的目标地址。 */
    private String targetAppAddress;

    //这个值是类似DEFAULT/XFIRE这种，也有可能是tr
    /** 协议类型。 */
    private String protocolType;

    /** 实例所属分组。 */
    private String group;

    /**
     * 返回供服务索引使用的名称。
     *
     * @return 文本值
     */
    public String getServiceName() {
        return serviceName;
    }

    /**
     * 设置供服务索引使用的名称。
     *
     * @param serviceName 供服务索引使用的名称
     */
    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    /**
     * 返回调用指定的目标地址。
     *
     * @return 文本值
     */
    public String getTargetAppAddress() {
        return targetAppAddress;
    }

    /**
     * 设置调用指定的目标地址。
     *
     * @param targetAppAddress 调用指定的目标地址
     */
    public void setTargetAppAddress(String targetAppAddress) {
        this.targetAppAddress = targetAppAddress;
    }

    /**
     * 返回协议类型。
     *
     * @return 文本值
     */
    public String getProtocolType() {
        return protocolType;
    }

    /**
     * 设置协议类型。
     *
     * @param protocolType 协议类型
     */
    public void setProtocolType(String protocolType) {
        this.protocolType = protocolType;
    }

    /**
     * 返回实例所属分组。
     *
     * @return 文本值
     */
    public String getGroup() {
        return group;
    }

    /**
     * 设置实例所属分组。
     *
     * @param group 实例所属分组
     */
    public void setGroup(String group) {
        this.group = group;
    }

    /**
     * 组装当前对象的文本表示，便于在日志与调试器中查看。
     *
     * @return 文本值
     */
    @Override
    public String toString() {
        final StringBuffer sb = new StringBuffer("UnSubscribeServiceRequest{");
        sb.append("serviceName='").append(serviceName).append('\'');
        sb.append(", targetAppAddress='").append(targetAppAddress).append('\'');
        sb.append(", protocolType='").append(protocolType).append('\'');
        sb.append(", group='").append(group).append('\'');
        sb.append('}');
        return sb.toString();
    }
}