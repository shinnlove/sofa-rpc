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
package com.alipay.sofa.rpc.transport;

import com.alipay.sofa.rpc.common.RpcOptions;
import com.alipay.sofa.rpc.listener.ChannelListener;
import com.alipay.sofa.rpc.server.ServerHandler;

import java.util.List;
import java.util.Map;

import static com.alipay.sofa.rpc.common.RpcConfigs.getBooleanValue;
import static com.alipay.sofa.rpc.common.RpcConfigs.getIntValue;
import static com.alipay.sofa.rpc.common.RpcConfigs.getStringValue;

/**
 * 约定服务端传输的配置和执行入口，供不同协议实现。
 *
 * Config of server transport
 *
 * @author <a href=mailto:zhanggeng.zg@antfin.com>GengZhang</a>
 */
public class ServerTransportConfig {

    /** 主机名或 IP 地址。 */
    private String                host             = getStringValue(RpcOptions.SERVER_HOST);

    /** 网络端口。 */
    private int                   port             = getIntValue(RpcOptions.SERVER_PORT_START);

    /** 服务的上下文路径。 */
    private String                contextPath      = getStringValue(RpcOptions.SERVER_CONTEXT_PATH);

    /** 持有当前组件或数据的容器。 */
    private String                container        = getStringValue(RpcOptions.DEFAULT_TRANSPORT);

    /** 监听端待处理连接队列配置。 */
    private int                   backlog          = getIntValue(RpcOptions.TRANSPORT_SERVER_BACKLOG);

    /** 协议类型。 */
    private String                protocolType     = getStringValue(RpcOptions.DEFAULT_PROTOCOL);
    private boolean               reuseAddr        = getBooleanValue(RpcOptions.TRANSPORT_SERVER_REUSE_ADDR);
    private boolean               keepAlive        = getBooleanValue(RpcOptions.TRANSPORT_SERVER_KEEPALIVE);

    /** 是否启用 TCP_NODELAY。 */
    private boolean               tcpNoDelay       = getBooleanValue(RpcOptions.TRANSPORT_SERVER_TCPNODELAY);

    /** 业务线程池允许的最大线程数。 */
    private int                   bizMaxThreads    = getIntValue(RpcOptions.SERVER_POOL_MAX);                //default business pool set to 200
    /** 业务线程池或其队列的类型。 */
    private String                bizPoolType      = getStringValue(RpcOptions.SERVER_POOL_TYPE);

    private boolean               useEpoll         = getBooleanValue(RpcOptions.TRANSPORT_USE_EPOLL);

    /** 业务线程池或其队列的类型。 */
    private String                bizPoolQueueType = getStringValue(RpcOptions.SERVER_POOL_QUEUE_TYPE);      // 队列类型
    /** 业务执行器的队列容量。 */
    private int                   bizPoolQueues    = getIntValue(RpcOptions.SERVER_POOL_QUEUE);              // 队列大小

    /** 接收连接使用的线程数。 */
    private int                   bossThreads      = getIntValue(RpcOptions.TRANSPORT_SERVER_BOSS_THREADS);  // boss线程,一个端口绑定到一个线程

    private int                   ioThreads        = getIntValue(RpcOptions.TRANSPORT_SERVER_IO_THREADS);    // worker线程==IO线程，一个长连接绑定到一个线程

    private int                   maxConnection    = getIntValue(RpcOptions.SERVER_ACCEPTS);                 // 最大连接数 default set to 100
    private int                   payload          = getIntValue(RpcOptions.TRANSPORT_PAYLOAD_MAX);          // 最大数据包 default set to 8M
    /** 当前读写操作使用的缓冲区。 */
    private int                   buffer           = getIntValue(RpcOptions.TRANSPORT_BUFFER_SIZE);          // 缓冲器大小
    private boolean               telnet           = getBooleanValue(RpcOptions.SERVER_TELNET);              // 是否允许telnet
    /** 线程是否以守护方式运行。 */
    private boolean               daemon           = getBooleanValue(RpcOptions.SERVER_DAEMON);              // 是否守护线程，true随主线程退出而退出，false需要主动退出

    /** 缓冲区容量下限。 */
    private int                   bufferMin        = getIntValue(RpcOptions.TRANSPORT_BUFFER_MIN);

    /** 缓冲区容量上限。 */
    private int                   bufferMax        = getIntValue(RpcOptions.TRANSPORT_BUFFER_MAX);

    /** 附加配置参数的映射。 */
    private Map<String, String>   parameters;                                                                //其他一些参数配置

    /** 参与通道事件的处理器或监听器。 */
    private List<ChannelListener> channelListeners;

    /** 处理入站请求的服务端组件。 */
    private ServerHandler         serverHandler;

    /**
     * 返回主机名或 IP 地址。
     *
     * @return 文本值
     */
    public String getHost() {
        return host;
    }

    /**
     * 设置主机名或 IP 地址。
     *
     * @param host 主机名或 IP 地址
     */
    public void setHost(String host) {
        this.host = host;
    }

    /**
     * 返回网络端口。
     *
     * @return 整型值
     */
    public int getPort() {
        return port;
    }

    /**
     * 设置网络端口。
     *
     * @param port 网络端口
     */
    public void setPort(int port) {
        this.port = port;
    }

    /**
     * 返回服务的上下文路径。
     *
     * @return 文本值
     */
    public String getContextPath() {
        return contextPath;
    }

    /**
     * 设置服务的上下文路径。
     *
     * @param contextPath 服务的上下文路径
     */
    public void setContextPath(String contextPath) {
        this.contextPath = contextPath;
    }

    /**
     * 返回持有当前组件或数据的容器。
     *
     * @return 文本值
     */
    public String getContainer() {
        return container;
    }

    /**
     * 设置持有当前组件或数据的容器。
     *
     * @param container 持有当前组件或数据的容器
     */
    public void setContainer(String container) {
        this.container = container;
    }

    /**
     * 返回监听端待处理连接队列配置。
     *
     * @return 整型值
     */
    public int getBacklog() {
        return backlog;
    }

    /**
     * 设置监听端待处理连接队列配置。
     *
     * @param backlog 监听端待处理连接队列配置
     */
    public void setBacklog(int backlog) {
        this.backlog = backlog;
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

    public boolean isReuseAddr() {
        return reuseAddr;
    }

    public void setReuseAddr(boolean reuseAddr) {
        this.reuseAddr = reuseAddr;
    }

    public boolean isKeepAlive() {
        return keepAlive;
    }

    public void setKeepAlive(boolean keepAlive) {
        this.keepAlive = keepAlive;
    }

    /**
     * 判断是否启用 TCP_NODELAY。
     *
     * @return 判断成立时返回 true
     */
    public boolean isTcpNoDelay() {
        return tcpNoDelay;
    }

    /**
     * 设置是否启用 TCP_NODELAY。
     *
     * @param tcpNoDelay 是否启用 TCP_NODELAY
     */
    public void setTcpNoDelay(boolean tcpNoDelay) {
        this.tcpNoDelay = tcpNoDelay;
    }

    /**
     * 返回业务线程池允许的最大线程数。
     *
     * @return 整型值
     */
    public int getBizMaxThreads() {
        return bizMaxThreads;
    }

    /**
     * 设置业务线程池允许的最大线程数。
     *
     * @param bizMaxThreads 业务线程池允许的最大线程数
     */
    public void setBizMaxThreads(int bizMaxThreads) {
        this.bizMaxThreads = bizMaxThreads;
    }

    /**
     * 返回业务线程池或其队列的类型。
     *
     * @return 文本值
     */
    public String getBizPoolType() {
        return bizPoolType;
    }

    /**
     * 设置业务线程池或其队列的类型。
     *
     * @param bizPoolType 业务线程池或其队列的类型
     */
    public void setBizPoolType(String bizPoolType) {
        this.bizPoolType = bizPoolType;
    }

    public boolean isUseEpoll() {
        return useEpoll;
    }

    public void setUseEpoll(boolean useEpoll) {
        this.useEpoll = useEpoll;
    }

    /**
     * 返回业务线程池或其队列的类型。
     *
     * @return 文本值
     */
    public String getBizPoolQueueType() {
        return bizPoolQueueType;
    }

    /**
     * 设置业务线程池或其队列的类型。
     *
     * @param bizPoolQueueType 业务线程池或其队列的类型
     */
    public void setBizPoolQueueType(String bizPoolQueueType) {
        this.bizPoolQueueType = bizPoolQueueType;
    }

    /**
     * 返回业务执行器的队列容量。
     *
     * @return 整型值
     */
    public int getBizPoolQueues() {
        return bizPoolQueues;
    }

    /**
     * 设置业务执行器的队列容量。
     *
     * @param bizPoolQueues 业务执行器的队列容量
     */
    public void setBizPoolQueues(int bizPoolQueues) {
        this.bizPoolQueues = bizPoolQueues;
    }

    /**
     * 返回接收连接使用的线程数。
     *
     * @return 整型值
     */
    public int getBossThreads() {
        return bossThreads;
    }

    /**
     * 设置接收连接使用的线程数。
     *
     * @param bossThreads 接收连接使用的线程数
     */
    public void setBossThreads(int bossThreads) {
        this.bossThreads = bossThreads;
    }

    public int getIoThreads() {
        return ioThreads;
    }

    public void setIoThreads(int ioThreads) {
        this.ioThreads = ioThreads;
    }

    public int getMaxConnection() {
        return maxConnection;
    }

    public void setMaxConnection(int maxConnection) {
        this.maxConnection = maxConnection;
    }

    public int getPayload() {
        return payload;
    }

    public void setPayload(int payload) {
        this.payload = payload;
    }

    /**
     * 返回当前读写操作使用的缓冲区。
     *
     * @return 整型值
     */
    public int getBuffer() {
        return buffer;
    }

    /**
     * 设置当前读写操作使用的缓冲区。
     *
     * @param buffer 当前读写操作使用的缓冲区
     */
    public void setBuffer(int buffer) {
        this.buffer = buffer;
    }

    public boolean isTelnet() {
        return telnet;
    }

    public void setTelnet(boolean telnet) {
        this.telnet = telnet;
    }

    /**
     * 返回线程是否以守护方式运行。
     *
     * @return 判断成立时返回 true
     */
    public boolean isDaemon() {
        return daemon;
    }

    /**
     * 设置线程是否以守护方式运行。
     *
     * @param daemon 线程是否以守护方式运行
     */
    public void setDaemon(boolean daemon) {
        this.daemon = daemon;
    }

    /**
     * 返回缓冲区容量下限。
     *
     * @return 整型值
     */
    public int getBufferMin() {
        return bufferMin;
    }

    /**
     * 设置缓冲区容量下限。
     *
     * @param bufferMin 缓冲区容量下限
     * @return 当前对象，便于继续配置
     */
    public ServerTransportConfig setBufferMin(int bufferMin) {
        this.bufferMin = bufferMin;
        return this;
    }

    /**
     * 返回缓冲区容量上限。
     *
     * @return 整型值
     */
    public int getBufferMax() {
        return bufferMax;
    }

    /**
     * 设置缓冲区容量上限。
     *
     * @param bufferMax 缓冲区容量上限
     * @return 当前对象，便于继续配置
     */
    public ServerTransportConfig setBufferMax(int bufferMax) {
        this.bufferMax = bufferMax;
        return this;
    }

    /**
     * 返回附加配置参数的映射。
     *
     * @return 键值映射
     */
    public Map<String, String> getParameters() {
        return parameters;
    }

    /**
     * 设置附加配置参数的映射。
     *
     * @param parameters 附加配置参数的映射
     */
    public void setParameters(Map<String, String> parameters) {
        this.parameters = parameters;
    }

    /**
     * 返回参与通道事件的处理器或监听器。
     *
     * @return 列表
     */
    public List<ChannelListener> getChannelListeners() {
        return channelListeners;
    }

    /**
     * 设置参与通道事件的处理器或监听器。
     *
     * @param channelListeners 参与通道事件的处理器或监听器
     */
    public void setChannelListeners(List<ChannelListener> channelListeners) {
        this.channelListeners = channelListeners;
    }

    /**
     * 返回处理入站请求的服务端组件。
     *
     * @return {@code ServerHandler} 类型的返回结果
     */
    public ServerHandler getServerHandler() {
        return serverHandler;
    }

    /**
     * 设置处理入站请求的服务端组件。
     *
     * @param serverHandler 处理入站请求的服务端组件
     */
    public void setServerHandler(ServerHandler serverHandler) {
        this.serverHandler = serverHandler;
    }
}
