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
package com.alipay.sofa.rpc.client;

import com.alipay.sofa.rpc.common.RpcConfigs;
import com.alipay.sofa.rpc.common.RpcOptions;
import com.alipay.sofa.rpc.common.utils.CommonUtils;
import com.alipay.sofa.rpc.common.utils.StringUtils;

import java.io.Serializable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 表示一个可调用实例的协议、主机、端口及权重等元数据；一次选择的结果就是一个这样的对象。
 *
 * 抽象的服务提供列表
 * <p>
 *
 * @author <a href=mailto:zhanggeng.zg@antfin.com>GengZhang</a>
 */
public class ProviderInfo implements Serializable, Cloneable {

    private static final long                             serialVersionUID = -6438690329875954051L;

    /**
     * 原始地址
     */
    private transient String                              originUrl;

    /**
     * 协议类型。
     *
     * The Protocol type.
     */
    private String                                        protocolType     = RpcConfigs
                                                                               .getStringValue(RpcOptions.DEFAULT_PROTOCOL);

    /**
     * 主机名或 IP 地址。
     *
     * The Ip.
     */
    private String                                        host;

    /**
     * 网络端口。
     *
     * The Port.
     */
    private int                                           port             = 80;

    /**
     * 资源或服务路径。
     *
     * The path
     */
    private String                                        path;

    /**
     * 序列化方式，服务端指定，以服务端的为准
     */
    private String                                        serializationType;

    /**
     * 对端或本次消息使用的 RPC 版本。
     *
     * The rpc Version
     */
    private int                                           rpcVersion;

    /**
     * 权重
     *
     * @see ProviderInfoAttrs#ATTR_WEIGHT 原始权重
     * @see ProviderInfoAttrs#ATTR_WARMUP_WEIGHT 预热权重
     */
    private transient volatile int                        weight           = RpcConfigs
                                                                               .getIntValue(RpcOptions.PROVIDER_WEIGHT);

    /**
     * 服务状态
     */
    private transient volatile ProviderStatus             status           = ProviderStatus.AVAILABLE;

    /**
     * 静态属性，不会变的
     */
    private final ConcurrentMap<String, String>           staticAttrs      = new ConcurrentHashMap<String, String>();

    /**
     * 动态属性，会动态变的 <br />
     * <p>
     * 例如动态权重，是否启用，预热标记等  invocationOptimizing
     */
    private final transient ConcurrentMap<String, Object> dynamicAttrs     = new ConcurrentHashMap<String, Object>();

    /**
     * Instantiates a new Provider.
     */
    public ProviderInfo() {

    }

    /**
     * 构造时保存主机名或 IP 地址和网络端口。
     *
     * Instantiates a new Provider.
     *
     * @param host the host
     * @param port the port
     */
    public ProviderInfo(String host, int port) {
        this.host = host;
        this.port = port;
    }

    /**
     * 构造时保存主机名或 IP 地址和网络端口。
     *
     * Instantiates a new Provider.
     *
     * @param host      the host
     * @param port      the port
     * @param originUrl the Origin url
     */
    public ProviderInfo(String host, int port, String originUrl) {
        this.host = host;
        this.port = port;
        this.originUrl = originUrl;
    }

    /**
     * 从URL里解析Provider
     *
     * @param url url地址
     * @return Provider对象 provider
     * @deprecated use {@link ProviderHelper#toProviderInfo(String)}
     */
    @Deprecated
    public static ProviderInfo valueOf(String url) {
        return ProviderHelper.toProviderInfo(url);
    }

    /**
     * 序列化到url.
     *
     * @return the string
     * @deprecated use {@link ProviderHelper#toUrl(ProviderInfo)}
     */
    @Deprecated
    public String toUrl() {
        return ProviderHelper.toUrl(this);
    }

    /**
     * 比较代表节点身份的字段，使地址集合可以判断前后两次通知是否指向同一个实例。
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

        ProviderInfo that = (ProviderInfo) o;

        if (port != that.port) {
            return false;
        }
        if (rpcVersion != that.rpcVersion) {
            return false;
        }
        if (protocolType != null ? !protocolType.equals(that.protocolType) : that.protocolType != null) {
            return false;
        }
        if (host != null ? !host.equals(that.host) : that.host != null) {
            return false;
        }
        if (path != null ? !path.equals(that.path) : that.path != null) {
            return false;
        }
        if (serializationType != null ? !serializationType.equals(that.serializationType)
            : that.serializationType != null) {
            return false;
        }
        // return staticAttrs != null ? staticAttrs.equals(that.staticAttrs) : that.staticAttrs == null;
        return true;
    }

    /**
     * 为当前对象的相等性约定计算散列值，供基于散列的容器使用。
     *
     * @return 整型值
     */
    @Override
    public int hashCode() {
        int result = (protocolType != null ? protocolType.hashCode() : 0);
        result = 31 * result + (host != null ? host.hashCode() : 0);
        result = 31 * result + port;
        result = 31 * result + (path != null ? path.hashCode() : 0);
        result = 31 * result + (serializationType != null ? serializationType.hashCode() : 0);
        result = 31 * result + rpcVersion;
        // result = 31 * result + (staticAttrs != null ? staticAttrs.hashCode() : 0);
        return result;
    }

    /**
     * 返回解析前的地址。
     *
     * Gets origin url.
     *
     * @return the origin url
     */
    public String getOriginUrl() {
        return originUrl;
    }

    /**
     * 设置解析前的地址。
     *
     * Sets origin url.
     *
     * @param originUrl the origin url
     * @return the origin url
     */
    public ProviderInfo setOriginUrl(String originUrl) {
        this.originUrl = originUrl;
        return this;
    }

    /**
     * 返回协议类型。
     *
     * Gets protocol type.
     *
     * @return the protocol type
     */
    public String getProtocolType() {
        return protocolType;
    }

    /**
     * 设置协议类型。
     *
     * Sets protocol type.
     *
     * @param protocolType the protocol type
     * @return the protocol type
     */
    public ProviderInfo setProtocolType(String protocolType) {
        this.protocolType = protocolType;
        return this;
    }

    /**
     * 返回主机名或 IP 地址。
     *
     * Gets host.
     *
     * @return the host
     */
    public String getHost() {
        return host;
    }

    /**
     * 设置主机名或 IP 地址。
     *
     * Sets host.
     *
     * @param host the host
     * @return the host
     */
    public ProviderInfo setHost(String host) {
        this.host = host;
        return this;
    }

    /**
     * 返回网络端口。
     *
     * Gets port.
     *
     * @return the port
     */
    public int getPort() {
        return port;
    }

    /**
     * 设置网络端口。
     *
     * Sets port.
     *
     * @param port the port
     * @return the port
     */
    public ProviderInfo setPort(int port) {
        this.port = port;
        return this;
    }

    /**
     * 返回资源或服务路径。
     *
     * Gets path.
     *
     * @return the path
     */
    public String getPath() {
        return path;
    }

    /**
     * 设置资源或服务路径。
     *
     * Sets path.
     *
     * @param path the path
     * @return the path
     */
    public ProviderInfo setPath(String path) {
        this.path = path;
        return this;
    }

    /**
     * 返回序列化方式，服务端指定，以服务端的为准。
     *
     * Gets serialization type.
     *
     * @return the serialization type
     */
    public String getSerializationType() {
        return serializationType;
    }

    /**
     * 设置序列化方式，服务端指定，以服务端的为准。
     *
     * Sets serialization type.
     *
     * @param serializationType the serialization type
     * @return the serialization type
     */
    public ProviderInfo setSerializationType(String serializationType) {
        this.serializationType = serializationType;
        return this;
    }

    /**
     * Gets weight.
     *
     * @return the weight
     */
    public int getWeight() {
        ProviderStatus status = getStatus();
        if (status == ProviderStatus.WARMING_UP) {
            try {
                // 还处于预热时间中
                Integer warmUpWeight = (Integer) getDynamicAttr(ProviderInfoAttrs.ATTR_WARMUP_WEIGHT);
                if (warmUpWeight != null) {
                    return warmUpWeight;
                }
            } catch (Exception e) {
                return weight;
            }
        }
        return weight;
    }

    /**
     * 设置负载均衡使用的节点权重。
     *
     * Sets weight.
     *
     * @param weight the weight
     * @return the weight
     */
    public ProviderInfo setWeight(int weight) {
        this.weight = weight;
        return this;
    }

    /**
     * 返回对端或本次消息使用的 RPC 版本。
     *
     * Gets sofa version.
     *
     * @return the sofa version
     */
    public int getRpcVersion() {
        return rpcVersion;
    }

    /**
     * 设置对端或本次消息使用的 RPC 版本。
     *
     * Sets sofa version.
     *
     * @param rpcVersion the sofa version
     * @return the sofa version
     */
    public ProviderInfo setRpcVersion(int rpcVersion) {
        this.rpcVersion = rpcVersion;
        return this;
    }

    /**
     * Gets status.
     *
     * @return the status
     */
    public ProviderStatus getStatus() {
        if (status == ProviderStatus.WARMING_UP) {
            Object dynamicAttr = getDynamicAttr(ProviderInfoAttrs.ATTR_WARM_UP_END_TIME);
            if (dynamicAttr != null && System.currentTimeMillis() > (Long) dynamicAttr) {
                // 如果已经过了预热时间，恢复为正常
                status = ProviderStatus.AVAILABLE;
                setDynamicAttr(ProviderInfoAttrs.ATTR_WARM_UP_END_TIME, null);
            }
        }
        return status;
    }

    /**
     * 设置当前对象的运行或处理状态。
     *
     * Sets status.
     *
     * @param status the status
     * @return the status
     */
    public ProviderInfo setStatus(ProviderStatus status) {
        this.status = status;
        return this;
    }

    /**
     * 返回静态属性，不会变的。
     *
     * Gets static attribute.
     *
     * @return the static attribute
     */
    public ConcurrentMap<String, String> getStaticAttrs() {
        return staticAttrs;
    }

    /**
     * 通过{@code this.staticAttrs.clear} 清空已有内容。
     *
     * Sets static attribute.
     *
     * @param staticAttrs the static attribute
     * @return the static attribute
     */
    public ProviderInfo setStaticAttrs(Map<String, String> staticAttrs) {
        this.staticAttrs.clear();
        if (CommonUtils.isNotEmpty(staticAttrs)) {
            this.staticAttrs.putAll(staticAttrs);
        }
        return this;
    }

    /**
     * 返回动态属性，会动态变的。
     *
     * Gets dynamic attribute.
     *
     * @return the dynamic attribute
     */
    public ConcurrentMap<String, Object> getDynamicAttrs() {
        return dynamicAttrs;
    }

    /**
     * 设置动态属性，会动态变的。
     *
     * Sets dynamic attribute.
     *
     * @param dynamicAttrs the dynamic attribute
     * @return this
     */
    public ProviderInfo setDynamicAttrs(Map<String, Object> dynamicAttrs) {
        this.dynamicAttrs.clear();
        this.dynamicAttrs.putAll(dynamicAttrs);
        return this;
    }

    /**
     * 按 {@code staticAttrKey} 从 {@code staticAttrs} 取得对应条目。
     *
     * gets static attribute.
     *
     * @param staticAttrKey the static attribute key
     * @return the static attribute Value
     */
    public String getStaticAttr(String staticAttrKey) {
        return staticAttrs.get(staticAttrKey);
    }

    /**
     * 通过{@code staticAttrs.remove} 移除相应条目，通过{@code staticAttrs.put} 写入键值映射。
     *
     * Sets static attribute.
     *
     * @param staticAttrKey   the static attribute key
     * @param staticAttrValue the static attribute value
     * @return the static attribute
     */
    public ProviderInfo setStaticAttr(String staticAttrKey, String staticAttrValue) {
        if (staticAttrValue == null) {
            staticAttrs.remove(staticAttrKey);
        } else {
            staticAttrs.put(staticAttrKey, staticAttrValue);
        }
        return this;
    }

    /**
     * 按 {@code dynamicAttrKey} 从 {@code dynamicAttrs} 取得对应条目。
     *
     * gets dynamic attribute.
     *
     * @param dynamicAttrKey the dynamic attribute key
     * @return the dynamic attribute Value
     */
    public Object getDynamicAttr(String dynamicAttrKey) {
        return dynamicAttrs.get(dynamicAttrKey);
    }

    /**
     * 通过{@code dynamicAttrs.remove} 移除相应条目，通过{@code dynamicAttrs.put} 写入键值映射。
     *
     * Sets dynamic attribute.
     *
     * @param dynamicAttrKey   the dynamic attribute key
     * @param dynamicAttrValue the dynamic attribute value
     * @return the dynamic attribute
     */
    public ProviderInfo setDynamicAttr(String dynamicAttrKey, Object dynamicAttrValue) {
        if (dynamicAttrValue == null) {
            dynamicAttrs.remove(dynamicAttrKey);
        } else {
            dynamicAttrs.put(dynamicAttrKey, dynamicAttrValue);
        }
        return this;
    }

    /**
     * 组装当前对象的文本表示，便于在日志与调试器中查看。
     *
     * @return 文本值
     */
    @Override
    public String toString() {
        return originUrl == null ? host + ":" + port : originUrl;
    }

    /**
     * 得到属性值，先去动态属性，再取静态属性
     *
     * @param key 属性Key
     * @return 属性值
     */
    public String getAttr(String key) {
        String val = StringUtils.toString(dynamicAttrs.get(key));
        return val == null ? staticAttrs.get(key) : val;
    }

    @Override
    public ProviderInfo clone() {
        ProviderInfo providerInfo = new ProviderInfo();
        providerInfo.originUrl = this.originUrl;
        providerInfo.protocolType = this.protocolType;
        providerInfo.host = this.host;
        providerInfo.port = this.port;
        providerInfo.path = this.path;
        providerInfo.serializationType = this.serializationType;
        providerInfo.rpcVersion = this.rpcVersion;
        providerInfo.weight = this.weight;
        providerInfo.status = this.status;
        providerInfo.staticAttrs.putAll(this.staticAttrs);
        providerInfo.dynamicAttrs.putAll(this.dynamicAttrs);
        return providerInfo;
    }
}
