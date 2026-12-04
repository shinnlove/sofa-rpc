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
package com.alipay.sofa.rpc.core.response;

import com.alipay.sofa.rpc.transport.AbstractByteBuf;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * 把业务结果、业务异常和框架错误信息带回调用端，代理据此还原业务方法的返回或异常。
 *
 * Sofa RPC Response class
 *
 * @author <a href=mailto:hongwei.yhw@antfin.com>HongWei Yi</a>
 */
public final class SofaResponse implements Serializable {

    private static final long         serialVersionUID = -4364536436151723421L;

    /**
     * 框架异常
     */
    private boolean                   isError          = false;

    /**
     * 框架异常的消息
     */
    private String                    errorMsg;

    /**
     * 业务返回或者业务异常
     */
    private Object                    appResponse;

    /**
     * 响应携带的附加属性。
     *
     * extensional properties
     */
    private Map<String, String>       responseProps;

    //====================== 下面是非传递属性 ===============

    /**
     * 序列化类型
     */
    private transient byte            serializeType;

    /**
     * 数据
     */
    private transient AbstractByteBuf data;

    /**
     * 返回响应中承载的业务返回值或业务异常。
     *
     * Gets app response.
     *
     * @return the app response
     */
    public Object getAppResponse() {
        return appResponse;
    }

    /**
     * 设置响应中承载的业务返回值或业务异常。
     *
     * Sets app response.
     *
     * @param response the response
     */
    public void setAppResponse(Object response) {
        appResponse = response;
    }

    /**
     * 判断是否携带框架错误信息，供代理和容错命令决定怎样处理本次响应。
     *
     * Is error boolean.
     *
     * @return the boolean
     */
    public boolean isError() {
        return isError;
    }

    /**
     * 返回失败原因的描述。
     *
     * Gets error msg.
     *
     * @return the error msg
     */
    public String getErrorMsg() {
        return errorMsg;
    }

    /**
     * 设置失败原因的描述。
     *
     * Sets error msg.
     *
     * @param error the error
     */
    public void setErrorMsg(String error) {
        if (error == null) {
            return;
        }
        errorMsg = error;
        isError = true;
    }

    /**
     * 返回响应携带的附加属性。
     *
     * Gets response prop.
     *
     * @param key the key
     * @return the response prop
     */
    public Object getResponseProp(String key) {
        return responseProps == null ? null : responseProps.get(key);
    }

    /**
     * 通过{@code responseProps.put} 写入键值映射。
     *
     * Add response prop.
     *
     * @param key   the key
     * @param value the value
     */
    public void addResponseProp(String key, String value) {
        if (responseProps == null) {
            responseProps = new HashMap<String, String>(16);
        }
        if (key != null && value != null) {
            responseProps.put(key, value);
        }
    }

    /**
     * 通过{@code responseProps.remove} 移除相应条目。
     *
     * Remove response props.
     *
     * @param key the key
     */
    public void removeResponseProp(String key) {
        if (responseProps != null && key != null) {
            responseProps.remove(key);
        }
    }

    /**
     * 返回响应携带的附加属性。
     *
     * Gets response props.
     *
     * @return the response props
     */
    public Map<String, String> getResponseProps() {
        return responseProps;
    }

    /**
     * 设置响应携带的附加属性。
     *
     * Sets response props.
     *
     * @param responseProps the response props
     */
    public void setResponseProps(Map<String, String> responseProps) {
        this.responseProps = responseProps;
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
    public SofaResponse setSerializeType(byte serializeType) {
        this.serializeType = serializeType;
        return this;
    }

    /**
     * 返回数据。
     *
     * Gets data.
     *
     * @return the data
     */
    public AbstractByteBuf getData() {
        return data;
    }

    /**
     * 设置数据。
     *
     * Sets data.
     *
     * @param data the data
     * @return the data
     */
    public SofaResponse setData(AbstractByteBuf data) {
        this.data = data;
        return this;
    }

    /**
     * 组装当前对象的文本表示，便于在日志与调试器中查看。
     *
     * @return 文本值
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(128);
        sb.append("SofaResponse[");
        sb.append("sofa-rpc exception=").append(isError).append(", ");
        sb.append("sofa-rpc errorMsg=").append(errorMsg).append(", ");
        sb.append("appResponse=").append(appResponse).append("]");
        return sb.toString();
    }
}