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
package com.alipay.sofa.rpc.transport.triple;

import com.alipay.sofa.common.config.SofaConfigs;
import com.alipay.sofa.rpc.client.ProviderInfo;
import com.alipay.sofa.rpc.common.RpcConfigs;
import com.alipay.sofa.rpc.common.RpcOptions;
import com.alipay.sofa.rpc.common.config.RpcConfigKeys;
import com.alipay.sofa.rpc.common.utils.NetUtils;
import com.alipay.sofa.rpc.context.RpcInternalContext;
import com.alipay.sofa.rpc.context.RpcInvokeContext;
import com.alipay.sofa.rpc.core.exception.RpcErrorType;
import com.alipay.sofa.rpc.core.exception.SofaRpcException;
import com.alipay.sofa.rpc.core.exception.SofaTimeOutException;
import com.alipay.sofa.rpc.core.request.SofaRequest;
import com.alipay.sofa.rpc.core.response.SofaResponse;
import com.alipay.sofa.rpc.event.ClientAfterSendEvent;
import com.alipay.sofa.rpc.event.ClientBeforeSendEvent;
import com.alipay.sofa.rpc.event.ClientSyncReceiveEvent;
import com.alipay.sofa.rpc.event.EventBus;
import com.alipay.sofa.rpc.ext.Extension;
import com.alipay.sofa.rpc.interceptor.ClientHeaderClientInterceptor;
import com.alipay.sofa.rpc.message.ResponseFuture;
import com.alipay.sofa.rpc.server.triple.TripleContants;
import com.alipay.sofa.rpc.transport.AbstractChannel;
import com.alipay.sofa.rpc.transport.ClientTransport;
import com.alipay.sofa.rpc.transport.ClientTransportConfig;
import io.grpc.ClientInterceptor;
import io.grpc.ConnectivityState;
import io.grpc.ManagedChannel;
import io.grpc.Status;
import io.grpc.StatusException;
import io.grpc.netty.shaded.io.grpc.netty.NettyChannelBuilder;

import java.net.InetSocketAddress;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;

/**
 * 适配 Triple 客户端的调用或通道生命周期，在 RPC 请求与 gRPC 通道之间传递数据。
 * 具体处理见{@link #syncSend}、{@link #convertToRpcException}。
 *
 * GRPC client transport
 *
 * @author LiangEn.LiWei; Yanqiang Oliver Luan (neokidd)
 * @date 2018.11.09 12:10 PM
 */
@Extension("tri")
public class TripleClientTransport extends ClientTransport {

    /** 候选或已经选中的提供方实例。 */
    protected ProviderInfo providerInfo;

    /** 承载数据读写的底层通道。 */
    protected ManagedChannel channel;

    /** 本端使用的网络地址。 */
    protected InetSocketAddress localAddress;

    /** 对端网络地址。 */
    protected InetSocketAddress remoteAddress;

    protected TripleInvoker tripleClientInvoker;

    /* <address, gRPC channels> */
    protected final static ConcurrentMap<String, ReferenceCountManagedChannel> channelMap = new ConcurrentHashMap<>();

    protected final static Object lock = new Object();

    protected static int KEEP_ALIVE_INTERVAL = SofaConfigs.getOrCustomDefault(
                                                    RpcConfigKeys.TRIPLE_CLIENT_KEEP_ALIVE_INTERVAL,
                                                    RpcConfigs.getIntValue(RpcConfigKeys.TRIPLE_CLIENT_KEEP_ALIVE_INTERVAL.getKey()));

    /**
     * The constructor
     *
     * @param transportConfig transport config
     */
    public TripleClientTransport(ClientTransportConfig transportConfig) {
        super(transportConfig);
        providerInfo = transportConfig.getProviderInfo();
        connect();
        remoteAddress = InetSocketAddress.createUnresolved(providerInfo.getHost(), providerInfo.getPort());
        localAddress = InetSocketAddress.createUnresolved(NetUtils.getLocalIpv4(), 0);// 端口不准
    }

    /**
     * 将处理交给{@link #buildClientInvoker}。
     *
     * @see com.alipay.sofa.rpc.transport.ClientTransport#connect
     */
    @Override
    public void connect() {
        if (isAvailable()) {
            return;
        }
        ProviderInfo providerInfo = transportConfig.getProviderInfo();
        channel = getSharedChannel(providerInfo);
        tripleClientInvoker = buildClientInvoker();
    }

    protected TripleClientInvoker buildClientInvoker() {
        return new TripleClientInvoker(transportConfig.getConsumerConfig(), providerInfo, channel);
    }

    /**
     * 通过{@code channelMap.remove} 移除相应条目。
     *
     * @see com.alipay.sofa.rpc.transport.ClientTransport#disconnect
     */
    @Override
    public void disconnect() {
        if (channel != null) {
            channel.shutdown();
            if (channel.isShutdown()) {
                channelMap.remove(providerInfo.toString(), (ReferenceCountManagedChannel) channel);
            }
            channel = null;
        }
    }

    @Override
    public void destroy() {
        disconnect();
    }

    /**
     * 检查本组件当前是否有能力受理或发送调用。
     *
     * @return 判断成立时返回 true
     * @see com.alipay.sofa.rpc.transport.ClientTransport#isAvailable
     */
    @Override
    public boolean isAvailable() {
        return channelAvailable(channel);
    }

    protected boolean channelAvailable(ManagedChannel channel) {
        if (channel == null) {
            return false;
        }
        ConnectivityState state = channel.getState(false);
        if (ConnectivityState.READY == state) {
            return true;
        }
        if (ConnectivityState.SHUTDOWN == state || ConnectivityState.TRANSIENT_FAILURE == state) {
            return false;
        }
        if (ConnectivityState.IDLE == state || ConnectivityState.CONNECTING == state) {
            return true;
        }
        return false;
    }

    /**
     * 此实现未提供该操作，调用时抛出 UnsupportedOperationException。
     *
     * @param channel 承载数据读写的底层通道
     * @see com.alipay.sofa.rpc.transport.ClientTransport#setChannel
     */
    @Override
    public void setChannel(AbstractChannel channel) {
        throw new UnsupportedOperationException("Not supported");
    }

    /**
     * 此实现未提供该操作，调用时抛出 UnsupportedOperationException。
     *
     * @return {@code AbstractChannel} 类型的返回结果
     * @see com.alipay.sofa.rpc.transport.ClientTransport#getChannel
     */
    @Override
    public AbstractChannel getChannel() {
        throw new UnsupportedOperationException("Not supported");
    }

    /**
     * 返回当前传输正在处理的请求数量。
     *
     * @return 整型值
     * @see com.alipay.sofa.rpc.transport.ClientTransport#currentRequests
     */
    @Override
    public int currentRequests() {
        return 0;
    }

    /**
     * 启动发送后交出异步结果，等待与完成由后续的 Future 或回调承担。
     *
     * @param request 待处理的请求
     * @param timeout 此操作的超时设置
     * @return {@code ResponseFuture} 类型的返回结果
     * @throws SofaRpcException RPC 调用或框架处理失败
     * @see com.alipay.sofa.rpc.transport.ClientTransport#asyncSend
     */
    @Override
    public ResponseFuture asyncSend(SofaRequest request, int timeout) throws SofaRpcException {
        SofaRpcException throwable = null;

        try {
            RpcInternalContext context = RpcInternalContext.getContext();
            beforeSend(context, request);
            RpcInvokeContext invokeContext = RpcInvokeContext.getContext();
            invokeContext.put(TripleContants.SOFA_REQUEST_KEY, request);
            invokeContext.put(TripleContants.SOFA_CONSUMER_CONFIG_KEY, transportConfig.getConsumerConfig());
            ResponseFuture responseFuture = tripleClientInvoker.asyncInvoke(request, timeout);
            if (request.getSofaResponseCallback() == null) {
                return responseFuture;
            }
        } catch (Exception e) {
            throwable = convertToRpcException(e);
            throw throwable;
        } finally {
            if (EventBus.isEnable(ClientAfterSendEvent.class)) {
                EventBus.post(new ClientAfterSendEvent(request));
            }
        }

        return null;
    }

    /**
     * 沿当前协议的传输路径发出请求，并在本次调用中取回响应。
     *
     * @param request 待处理的请求
     * @param timeout 此操作的超时设置
     * @return 携带业务结果或错误信息的 RPC 响应
     * @throws SofaRpcException RPC 调用或框架处理失败
     * @see com.alipay.sofa.rpc.transport.ClientTransport#syncSend
     */
    @Override
    public SofaResponse syncSend(SofaRequest request, int timeout) throws SofaRpcException {
        SofaResponse sofaResponse = null;
        SofaRpcException throwable = null;

        try {
            RpcInternalContext context = RpcInternalContext.getContext();
            beforeSend(context, request);
            RpcInvokeContext invokeContext = RpcInvokeContext.getContext();
            invokeContext.put(TripleContants.SOFA_REQUEST_KEY, request);
            invokeContext.put(TripleContants.SOFA_CONSUMER_CONFIG_KEY, transportConfig.getConsumerConfig());
            sofaResponse = tripleClientInvoker.invoke(request, timeout);
            return sofaResponse;
        } catch (Exception e) {
            throwable = convertToRpcException(e);
            throw throwable;
        } finally {
            if (EventBus.isEnable(ClientAfterSendEvent.class)) {
                EventBus.post(new ClientAfterSendEvent(request));
            }
            if (EventBus.isEnable(ClientSyncReceiveEvent.class)) {
                EventBus.post(new ClientSyncReceiveEvent(transportConfig.getConsumerConfig(),
                        transportConfig.getProviderInfo(), request, sofaResponse, throwable));
            }
        }
    }

    /**
     * 此实现未提供该操作，调用时抛出 UnsupportedOperationException。
     *
     * @param message RPC 请求
     * @param timeout 此操作的超时设置
     * @throws SofaRpcException RPC 调用或框架处理失败
     * @see com.alipay.sofa.rpc.transport.ClientTransport#oneWaySend
     */
    @Override
    public void oneWaySend(SofaRequest message, int timeout) throws SofaRpcException {
        throw new UnsupportedOperationException("Not supported");
    }

    /**
     * 此实现未提供该操作，调用时抛出 UnsupportedOperationException。
     *
     * @param response 本次调用的响应
     * @see com.alipay.sofa.rpc.transport.ClientTransport#receiveRpcResponse
     */
    @Override
    public void receiveRpcResponse(SofaResponse response) {
        throw new UnsupportedOperationException("Not supported");
    }

    /**
     * 此实现未提供该操作，调用时抛出 UnsupportedOperationException。
     *
     * @param request 待处理的请求
     * @see com.alipay.sofa.rpc.transport.ClientTransport#handleRpcRequest
     */
    @Override
    public void handleRpcRequest(SofaRequest request) {
        throw new UnsupportedOperationException("Not supported");
    }

    /**
     * 返回对端网络地址。
     *
     * @return {@code InetSocketAddress} 类型的返回结果
     * @see com.alipay.sofa.rpc.transport.ClientTransport#remoteAddress
     */
    @Override
    public InetSocketAddress remoteAddress() {
        return remoteAddress;
    }

    /**
     * 返回本端使用的网络地址。
     *
     * @return {@code InetSocketAddress} 类型的返回结果
     * @see com.alipay.sofa.rpc.transport.ClientTransport#localAddress
     */
    @Override
    public InetSocketAddress localAddress() {
        return localAddress;
    }

    /**
     * 相关处理见{@link #channelAvailable}、{@link #initChannel}。
     *
     * Get shared channel connection
     *
     * @param url 当前操作使用的地址
     * @return {@code ReferenceCountManagedChannel} 类型的返回结果
     */
    private ReferenceCountManagedChannel getSharedChannel(ProviderInfo url) {
        String key = url.toString();
        ReferenceCountManagedChannel channel = channelMap.get(key);

        if (channelAvailable(channel)) {
            channel.incrementAndGetCount();
            return channel;
        } else if (channel != null) {
            channel.shutdownNow();
        }

        synchronized (lock) {
            channel = channelMap.get(key);
            // double check
            if (channelAvailable(channel)) {
                channel.incrementAndGetCount();
            } else {
                channel = new ReferenceCountManagedChannel(initChannel(url));
                channel.incrementAndGetCount();
                channelMap.put(key, channel);
            }
        }

        return channel;
    }

    /**
     * 为新建立的通道安装本协议所需的处理器。
     *
     * Create new connection
     *
     * @param url 当前操作使用的地址
     * @return {@code ManagedChannel} 类型的返回结果
     */
    private ManagedChannel initChannel(ProviderInfo url) {
        ClientInterceptor clientHeaderClientInterceptor = buildClientHeaderClientInterceptor();
        NettyChannelBuilder builder = NettyChannelBuilder.forAddress(url.getHost(), url.getPort());
        builder.usePlaintext();
        builder.disableRetry();
        builder.intercept(clientHeaderClientInterceptor);
        builder.maxInboundMetadataSize(RpcConfigs.getIntValue(RpcOptions.TRANSPORT_GRPC_MAX_INBOUND_METADATA_SIZE));
        builder.maxInboundMessageSize(RpcConfigs.getIntValue(RpcOptions.TRANSPORT_GRPC_MAX_INBOUND_MESSAGE_SIZE));

        if (KEEP_ALIVE_INTERVAL > 0) {
            builder.keepAliveWithoutCalls(true);
            builder.keepAliveTime(KEEP_ALIVE_INTERVAL, TimeUnit.SECONDS);
        }

        return builder.build();
    }

    protected ClientInterceptor buildClientHeaderClientInterceptor() {
        return new ClientHeaderClientInterceptor();
    }

    /**
     * 调用前设置一些属性
     *
     * @param context RPC上下文
     * @param request 请求对象
     */
    protected void beforeSend(RpcInternalContext context, SofaRequest request) {
        context.setLocalAddress(localAddress());
        if (EventBus.isEnable(ClientBeforeSendEvent.class)) {
            EventBus.post(new ClientBeforeSendEvent(request));
        }
    }

    /**
     * 转换调用出现的异常为RPC异常
     *
     * @param e 异常
     * @return RPC异常
     */
    protected SofaRpcException convertToRpcException(Exception e) {
        SofaRpcException exception;
        if (e instanceof SofaRpcException) {
            exception = (SofaRpcException) e;
            return exception;
        }
        Status status = Status.fromThrowable(e);
        StatusException grpcException = status.asException();

        if (status.getCode() == Status.DEADLINE_EXCEEDED.getCode()) {
            exception = new SofaTimeOutException(grpcException);
        } else if (status.getCode() == Status.NOT_FOUND.getCode()) {
            exception = new SofaRpcException(RpcErrorType.SERVER_NOT_FOUND_INVOKER, grpcException);
        } else if (status.getCode() == Status.UNAVAILABLE.getCode()) {
            exception = new SofaRpcException(RpcErrorType.CLIENT_NETWORK, grpcException);
        } else if (status.getCode() == Status.RESOURCE_EXHAUSTED.getCode()) {
            exception = new SofaRpcException(RpcErrorType.SERVER_BUSY, grpcException);
        } else {
            exception = new SofaRpcException(RpcErrorType.CLIENT_UNDECLARED_ERROR, grpcException);
        }
        return exception;
    }
}