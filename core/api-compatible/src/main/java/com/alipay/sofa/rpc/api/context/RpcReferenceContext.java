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
 * RPC Reference Context
 *
 * @author <a href=mailto:hongwei.yhw@antfin.com>hongwei.yhw</a>
 */
public class RpcReferenceContext {

    /** 标识当前调用或追踪链路的编号。 */
    protected String         traceId;

    /** 标识当前调用或追踪链路的编号。 */
    protected String         rpcId;

    /**
     * 业务接口名称。
     * service interface
     */
    protected String         interfaceName;

    /**
     * 业务方法名。
     * service invoke method
     */
    protected String         methodName;

    /**
     * 区分同接口服务实例分组的标识。
     * uniqueId
     */
    protected String         uniqueId;

    /**
     * 供服务索引使用的名称。
     * unique service name
     */
    protected String         serviceName;

    /** is generic service */
    protected boolean        isGeneric;

    /**
     * 调用的目标应用。
     * target appName
     */
    protected String         targetAppName;

    /**
     * 调用指定的目标地址。
     * target url
     */
    protected String         targetUrl;

    /**
     * 当前使用的通信协议。
     * RPC protocol, such as TR
     */
    protected String         protocol;

    /**
     * 同步、异步或单向等调用方式。
     * RPC invoke type, such as sync, oneway
     */
    protected String         invokeType;

    /** RPC route trace
     * 本次选址留下的路由记录。
     *
     for example: TURL>CFS>RDM, it indicate route trace is: test-url to config server to random select */
    protected String         routeRecord;

    protected long           connEstablishedSpan;

    /**
     * 当前阶段记录的耗时。
     * cost time (ms)
     */
    protected long           costTime;

    /** result code
     * 供调用方判断结果的状态码。
     *
     * 00: success, 01: application exception, 02: framework exception, 03: timeout exception, 04: route exception */
    protected ResultCodeEnum resultCode;

    /**
     * 对应消息的数据大小。
     * request size
     */
    protected long           requestSize;

    /**
     * 对应消息的数据大小。
     * response size
     */
    protected long           responseSize;

    /**
     * 通信对端的主机或 IP。
     * client ip
     */
    String                   clientIP;

    /** rpc客户端端口号 */
    int                      clientPort;

    /**
     * 返回业务接口名称。
     *
     * @return 文本值
     */
    public String getInterfaceName() {
        return interfaceName;
    }

    /**
     * 设置业务接口名称。
     *
     * @param interfaceName 业务接口名称
     */
    public void setInterfaceName(String interfaceName) {
        this.interfaceName = interfaceName;
    }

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
     * 返回区分同接口服务实例分组的标识。
     *
     * @return 文本值
     */
    public String getUniqueId() {
        return uniqueId;
    }

    /**
     * 设置区分同接口服务实例分组的标识。
     *
     * @param uniqueId 区分同接口服务实例分组的标识
     */
    public void setUniqueId(String uniqueId) {
        this.uniqueId = uniqueId;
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
     * 判断当前配置是否启用泛化调用。
     *
     * @return 判断成立时返回 true
     */
    public boolean isGeneric() {
        return isGeneric;
    }

    public void setGeneric(boolean generic) {
        this.isGeneric = generic;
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
     * 返回调用的目标应用。
     *
     * @return 文本值
     */
    public String getTargetAppName() {
        return targetAppName;
    }

    /**
     * 设置调用的目标应用。
     *
     * @param targetAppName 调用的目标应用
     */
    public void setTargetAppName(String targetAppName) {
        this.targetAppName = targetAppName;
    }

    /**
     * 返回调用指定的目标地址。
     *
     * @return 文本值
     */
    public String getTargetUrl() {
        return targetUrl;
    }

    /**
     * 设置调用指定的目标地址。
     *
     * @param targetUrl 调用指定的目标地址
     */
    public void setTargetUrl(String targetUrl) {
        this.targetUrl = targetUrl;
    }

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
     * 返回同步、异步或单向等调用方式。
     *
     * @return 文本值
     */
    public String getInvokeType() {
        return invokeType;
    }

    /**
     * 设置同步、异步或单向等调用方式。
     *
     * @param invokeType 同步、异步或单向等调用方式
     */
    public void setInvokeType(String invokeType) {
        this.invokeType = invokeType;
    }

    /**
     * 返回本次选址留下的路由记录。
     *
     * @return 文本值
     */
    public String getRouteRecord() {
        return routeRecord;
    }

    /**
     * 设置本次选址留下的路由记录。
     *
     * @param routeRecord 本次选址留下的路由记录
     */
    public void setRouteRecord(String routeRecord) {
        this.routeRecord = routeRecord;
    }

    public long getConnEstablishedSpan() {
        return connEstablishedSpan;
    }

    public void setConnEstablishedSpan(long connEstablishedSpan) {
        this.connEstablishedSpan = connEstablishedSpan;
    }

    /**
     * 返回当前阶段记录的耗时。
     *
     * @return 长整型值
     */
    public long getCostTime() {
        return costTime;
    }

    /**
     * 设置当前阶段记录的耗时。
     *
     * @param costTime 当前阶段记录的耗时
     */
    public void setCostTime(long costTime) {
        this.costTime = costTime;
    }

    /**
     * 返回供调用方判断结果的状态码。
     *
     * @return {@code ResultCodeEnum} 类型的返回结果
     */
    public ResultCodeEnum getResultCode() {
        return resultCode;
    }

    /**
     * 设置供调用方判断结果的状态码。
     *
     * @param resultCode 供调用方判断结果的状态码
     */
    public void setResultCode(ResultCodeEnum resultCode) {
        this.resultCode = resultCode;
    }

    /**
     * 返回对应消息的数据大小。
     *
     * @return 长整型值
     */
    public long getRequestSize() {
        return requestSize;
    }

    /**
     * 设置对应消息的数据大小。
     *
     * @param requestSize 对应消息的数据大小
     */
    public void setRequestSize(long requestSize) {
        this.requestSize = requestSize;
    }

    /**
     * 返回对应消息的数据大小。
     *
     * @return 长整型值
     */
    public long getResponseSize() {
        return responseSize;
    }

    /**
     * 设置对应消息的数据大小。
     *
     * @param responseSize 对应消息的数据大小
     */
    public void setResponseSize(long responseSize) {
        this.responseSize = responseSize;
    }

    /**
     * 返回通信对端的主机或 IP。
     *
     * @return 文本值
     */
    public String getClientIP() {
        return clientIP;
    }

    /**
     * 设置通信对端的主机或 IP。
     *
     * @param clientIP 通信对端的主机或 IP
     */
    public void setClientIP(String clientIP) {
        this.clientIP = clientIP;
    }

    /**
     * 返回通信对端的主机或 IP。
     *
     * @return 文本值
     */
    @Deprecated
    public String getClinetIP() {
        return clientIP;
    }

    @Deprecated
    public void setClinetIP(String clientIP) {
        this.clientIP = clientIP;
    }

    /**
     * 返回rpc客户端端口号。
     *
     * @return 整型值
     */
    public int getClientPort() {
        return clientPort;
    }

    /**
     * 设置rpc客户端端口号。
     *
     * @param clientPort 整型值
     */
    public void setClientPort(int clientPort) {
        this.clientPort = clientPort;
    }
}
