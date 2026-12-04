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

import com.alipay.sofa.rpc.log.Logger;
import com.alipay.sofa.rpc.log.LoggerFactory;
import io.grpc.CallOptions;
import io.grpc.ClientCall;
import io.grpc.ConnectivityState;
import io.grpc.ManagedChannel;
import io.grpc.MethodDescriptor;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 适配 Triple 客户端的调用或通道生命周期，在 RPC 请求与 gRPC 通道之间传递数据。
 * 具体处理见{@link #shutdown}、{@link #newCall}。
 *
 * Also see ReferenceCountExchangeClient
 */
public class ReferenceCountManagedChannel extends ManagedChannel {

    private final static Logger  LOGGER         = LoggerFactory.getLogger(ReferenceCountManagedChannel.class);

    private final AtomicInteger  referenceCount = new AtomicInteger(0);

    private final ManagedChannel grpcChannel;

    /**
     * 构造时以 {@code delegated} 初始化 {@code grpcChannel}。
     *
     * @param delegated {@code ManagedChannel} 类型的 {@code delegated}
     */
    public ReferenceCountManagedChannel(ManagedChannel delegated) {
        this.grpcChannel = delegated;
    }

    /**
     * 委托 {@code referenceCount.incrementAndGet} 处理。
     *
     * The reference count of current ExchangeClient, connection will be closed if all invokers destroyed.
     */
    public void incrementAndGetCount() {
        referenceCount.incrementAndGet();
    }

    /**
     * 通过{@code referenceCount.decrementAndGet} 原子递减计数。
     *
     * @return {@code ManagedChannel} 类型的返回结果
     */
    @Override
    public ManagedChannel shutdown() {
        int remainReferenceCount = referenceCount.decrementAndGet();
        try {
            if (remainReferenceCount <= 0) {
                ManagedChannel shutdown = grpcChannel.shutdown();
                shutdown.awaitTermination(5, TimeUnit.SECONDS);
                return shutdown;
            }
        } catch (InterruptedException e) {
            LOGGER.warn("Triple channel shut down interrupted.");
        } finally {
            LOGGER.info("ReferenceCountManagedChannel {} shutdown remain referenceCount: {}", this,
                remainReferenceCount);
        }
        return grpcChannel;
    }

    /**
     * 委托 {@code grpcChannel.isShutdown} 处理并返回其结果。
     *
     * @return 判断成立时返回 true
     */
    @Override
    public boolean isShutdown() {
        return grpcChannel.isShutdown();
    }

    /**
     * 委托 {@code grpcChannel.isTerminated} 处理并返回其结果。
     *
     * @return 判断成立时返回 true
     */
    @Override
    public boolean isTerminated() {
        return grpcChannel.isTerminated();
    }

    @Override
    public ManagedChannel shutdownNow() {
        // TODO
        return shutdown();
    }

    /**
     * 委托 {@code grpcChannel.awaitTermination} 处理并返回其结果。
     *
     * @param timeout 此操作的超时设置
     * @param unit {@code TimeUnit} 类型的 {@code unit}
     * @return 判断成立时返回 true
     * @throws InterruptedException 等待过程中线程被中断
     */
    @Override
    public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
        return grpcChannel.awaitTermination(timeout, unit);
    }

    /**
     * 委托 {@code grpcChannel.newCall} 处理并返回其结果。
     *
     * @param <RequestT> 方法类型参数
     * @param <ResponseT> 方法类型参数
     * @param methodDescriptor {@code MethodDescriptor} 类型的 {@code methodDescriptor}
     * @param callOptions {@code CallOptions} 类型的 {@code callOptions}
     * @return {@code ClientCall<RequestT, ResponseT>} 类型的返回结果
     */
    @Override
    public <RequestT, ResponseT> ClientCall<RequestT, ResponseT> newCall(MethodDescriptor<RequestT, ResponseT> methodDescriptor,
                                                                         CallOptions callOptions) {
        return grpcChannel.newCall(methodDescriptor, callOptions);
    }

    /**
     * 委托 {@code grpcChannel.authority} 处理并返回其结果。
     *
     * @return 文本值
     */
    @Override
    public String authority() {
        return grpcChannel.authority();
    }

    /**
     * 委托 {@code this.grpcChannel.getState} 处理并返回其结果。
     *
     * @param requestConnection 布尔值
     * @return {@code ConnectivityState} 类型的返回结果
     */
    @Override
    public ConnectivityState getState(boolean requestConnection) {
        return this.grpcChannel.getState(requestConnection);
    }
}
