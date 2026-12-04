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
package com.alipay.sofa.rpc.api.context;

/**
 * 兼容旧有 RPC API 的调用状态或结果表示，供旧接口与当前框架衔接。
 *
 * RPC Service Context
 *
 * @author <a href=mailto:hongwei.yhw@antfin.com>hongwei.yhw</a>
 */
public class RpcServiceContext {

    /** 标识当前调用或追踪链路的编号。 */
    protected String traceId;

    /** 标识当前调用或追踪链路的编号。 */
    protected String rpcId;

    /**
     * 业务方法名。
     * service invoke method
     */
    protected String methodName;

    /**
     * 供服务索引使用的名称。
     * service unique name
     */
    protected String serviceName;

    /**
     * 调用方应用名。
     * target appName
     */
    protected String callerAppName;

    /**
     * 调用方地址。
     * target url
     */
    protected String callerUrl;

    /**
     * 返回业务方法名。
     *
     * @return 文本值
     */
    public String getMethodName() {
        return methodName;
    }

    /**
     * 设置业务方法名。
     *
     * @param methodName 业务方法名
     */
    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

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
     * 返回标识当前调用或追踪链路的编号。
     *
     * @return 文本值
     */
    public String getTraceId() {
        return traceId;
    }

    /**
     * 设置标识当前调用或追踪链路的编号。
     *
     * @param traceId 标识当前调用或追踪链路的编号
     */
    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    /**
     * 返回标识当前调用或追踪链路的编号。
     *
     * @return 文本值
     */
    public String getRpcId() {
        return rpcId;
    }

    /**
     * 设置标识当前调用或追踪链路的编号。
     *
     * @param rpcId 标识当前调用或追踪链路的编号
     */
    public void setRpcId(String rpcId) {
        this.rpcId = rpcId;
    }

    /**
     * 返回调用方应用名。
     *
     * @return 文本值
     */
    public String getCallerAppName() {
        return callerAppName;
    }

    /**
     * 设置调用方应用名。
     *
     * @param callerAppName 调用方应用名
     */
    public void setCallerAppName(String callerAppName) {
        this.callerAppName = callerAppName;
    }

    /**
     * 返回调用方地址。
     *
     * @return 文本值
     */
    public String getCallerUrl() {
        return callerUrl;
    }

    /**
     * 设置调用方地址。
     *
     * @param callerUrl 调用方地址
     */
    public void setCallerUrl(String callerUrl) {
        this.callerUrl = callerUrl;
    }

}
