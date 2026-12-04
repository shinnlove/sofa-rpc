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
package com.alipay.sofa.rpc.core.request;

import com.alipay.sofa.rpc.common.RpcConstants;
import com.alipay.sofa.rpc.core.invoke.SofaResponseCallback;
import com.alipay.sofa.rpc.transport.AbstractByteBuf;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * 保存一次业务调用的服务标识、方法名、参数类型签名和参数值。两端各自持有本地 Method。
 * 实现入口见{@link #addRequestProp}、{@link #addRequestProps}。
 *
 * Based on RequestBase, add some extensional properties, such as requestProps
 * <p>
 * INFO: this object will create in every RPC request
 *
 * @author <a href=mailto:hongwei.yhw@antfin.com>HongWei Yi</a>
 */
public class SofaRequest extends RequestBase {

    private static final long   serialVersionUID = 7329530374415722876L;

    /**
     * 调用的目标应用。
     *
     * Target app name. If progress of 'AppA' want to call the progress which contains two apps('AppB1' and 'AppB2'),
     * You need specified the target app name here. such as 'AppB2'
     */
    private String              targetAppName;

    /**
     * 请求携带的附加属性。
     *
     * Extensional properties of request
     */
    private Map<String, Object> requestProps;

    /**
     * 返回请求携带的附加属性。
     *
     * Gets request prop.
     *
     * @param key the key
     * @return request prop
     */
    public Object getRequestProp(String key) {
        return requestProps != null ? requestProps.get(key) : null;
    }

    /**
     * 通过{@code requestProps.put} 写入键值映射。
     *
     * Add request prop.
     *
     * @param key   the key
     * @param value the value
     */
    public void addRequestProp(String key, Object value) {
        if (key == null || value == null) {
            return;
        }
        if (requestProps == null) {
            requestProps = new HashMap<String, Object>(16);
        }
        requestProps.put(key, value);
    }

    /**
     * 通过{@code requestProps.remove} 移除相应条目。
     *
     * Remove request prop.
     *
     * @param key the key
     */
    public void removeRequestProp(String key) {
        if (key == null) {
            return;
        }
        if (requestProps != null) {
            requestProps.remove(key);
        }
    }

    /**
     * Add request props.
     *
     * @param map the map
     */
    public void addRequestProps(Map<String, Object> map) {
        if (map == null || map.isEmpty()) {
            return;
        }
        if (requestProps == null) {
            requestProps = new HashMap<String, Object>(16);
        }
        requestProps.putAll(map);
    }

    /**
     * 返回请求携带的附加属性。
     *
     * Gets request props.
     *
     * @return the request props
     */
    public Map<String, Object> getRequestProps() {
        return requestProps;
    }

    /**
     * 返回调用的目标应用。
     *
     * Gets target app name.
     *
     * @return the target app name
     */
    public String getTargetAppName() {
        return targetAppName;
    }

    /**
     * 设置调用的目标应用。
     *
     * Sets target app name.
     *
     * @param targetAppName the target app name
     */
    public void setTargetAppName(String targetAppName) {
        this.targetAppName = targetAppName;
    }

    //====================== 下面是非传递属性 ===============
    /**
     * 方法对象(为了减少反射缓存）
     */
    private transient Method               method;

    /**
     * 接口名
     */
    private transient String               interfaceName;

    /**
     * 序列化类型
     */
    private transient byte                 serializeType;

    /**
     * 请求数据
     */
    private transient AbstractByteBuf      data;

    /**
     * 调用类型（客户端使用）
     */
    private transient String               invokeType;

    /**
     * 用户层服务回调类，调用级别（客户端使用）
     */
    private transient SofaResponseCallback sofaResponseCallback;

    /**
     * 用户层请求超时，调用级别（客户端使用）
     */
    private transient Integer              timeout;

    /**
     * 返回本进程持有的反射 Method；在 Bolt 接收端，该对象来自提供方发布时创建的方法索引。
     *
     * Gets method.
     *
     * @return the method
     */
    public Method getMethod() {
        return method;
    }

    /**
     * 设置本地解析的反射方法。
     *
     * Sets method.
     *
     * @param method the method
     */
    public void setMethod(Method method) {
        this.method = method;
    }

    /**
     * 返回序列化方式的标识。
     *
     * Gets serialize type.
     *
     * @return the serialize type
     */
    public byte getSerializeType() {
        return serializeType;
    }

    /**
     * 设置序列化方式的标识。
     *
     * Sets serialize type.
     *
     * @param serializeType the serialize type
     * @return the serialize type
     */
    public SofaRequest setSerializeType(byte serializeType) {
        this.serializeType = serializeType;
        return this;
    }

    /**
     * 返回同步、异步或单向等调用方式。
     *
     * Gets invoke type.
     *
     * @return the invoke type
     */
    public String getInvokeType() {
        return invokeType;
    }

    /**
     * 设置同步、异步或单向等调用方式。
     *
     * Sets invoke type.
     *
     * @param invokeType the invoke type
     * @return the invoke type
     */
    public SofaRequest setInvokeType(String invokeType) {
        this.invokeType = invokeType;
        return this;
    }

    /**
     * 返回业务接口名称。
     *
     * Gets interface name.
     *
     * @return the interface name
     */
    public String getInterfaceName() {
        return interfaceName;
    }

    /**
     * 设置业务接口名称。
     *
     * Sets interface name.
     *
     * @param interfaceName the interface name
     */
    public void setInterfaceName(String interfaceName) {
        this.interfaceName = interfaceName;
    }

    /**
     * 返回用户层服务回调类，调用级别（客户端使用）。
     *
     * Gets sofa response callback.
     *
     * @return the sofa response callback
     */
    public SofaResponseCallback getSofaResponseCallback() {
        return sofaResponseCallback;
    }

    /**
     * 设置用户层服务回调类，调用级别（客户端使用）。
     *
     * Sets sofa response callback.
     *
     * @param sofaResponseCallback the sofa response callback
     * @return the sofa response callback
     */
    public SofaRequest setSofaResponseCallback(SofaResponseCallback sofaResponseCallback) {
        this.sofaResponseCallback = sofaResponseCallback;
        return this;
    }

    /**
     * 返回此操作的超时设置。
     *
     * Gets timeout.
     *
     * @return the timeout
     */
    public Integer getTimeout() {
        return timeout;
    }

    /**
     * 设置此操作的超时设置。
     *
     * Sets timeout.
     *
     * @param timeout the timeout
     * @return the timeout
     */
    public SofaRequest setTimeout(Integer timeout) {
        this.timeout = timeout;
        return this;
    }

    /**
     * 返回请求数据。
     *
     * Gets data.
     *
     * @return the data
     */
    public AbstractByteBuf getData() {
        return data;
    }

    /**
     * 设置请求数据。
     *
     * Sets data.
     *
     * @param data the data
     * @return the data
     */
    public SofaRequest setData(AbstractByteBuf data) {
        this.data = data;
        return this;
    }

    /**
     * 是否异步请求
     *
     * @return 如果是Future和Callback，是异步请求
     */
    public boolean isAsync() {
        return RpcConstants.INVOKER_TYPE_CALLBACK.equals(invokeType)
            || RpcConstants.INVOKER_TYPE_FUTURE.equals(invokeType)
            || RpcConstants.INVOKER_TYPE_BI_STREAMING.equals(invokeType)
            || RpcConstants.INVOKER_TYPE_SERVER_STREAMING.equals(invokeType)
            || RpcConstants.INVOKER_TYPE_CLIENT_STREAMING.equals(invokeType);
    }
}