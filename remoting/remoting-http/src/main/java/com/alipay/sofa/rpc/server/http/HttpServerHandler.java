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
package com.alipay.sofa.rpc.server.http;

import com.alipay.sofa.rpc.common.cache.ReflectCache;
import com.alipay.sofa.rpc.core.request.SofaRequest;
import com.alipay.sofa.rpc.invoke.Invoker;
import com.alipay.sofa.rpc.server.ProviderProxyInvoker;
import com.alipay.sofa.rpc.server.ServerHandler;
import com.alipay.sofa.rpc.transport.AbstractChannel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.http2.Http2ConnectionEncoder;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 在 Netty 入站回调中处理相应版本的 HTTP 消息，交给服务端任务。
 * 具体处理见{@link #handleHttp2Request}、{@link #handleHttp1Request}。
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 * @since 5.4.0
 */
public class HttpServerHandler implements ServerHandler {

    /**
     * Invoker列表，接口--> Invoker
     */
    protected Map<String, Invoker> invokerMap      = new ConcurrentHashMap<String, Invoker>();

    /**
     * 当前Client正在发送的调用数量
     */
    protected AtomicInteger        processingCount = new AtomicInteger(0);

    /**
     * 业务线程池
     */
    protected ThreadPoolExecutor   bizThreadPool;

    /**
     * 返回服务唯一名到本地调用器的分发表。
     *
     * @return 键值映射
     */
    public Map<String, Invoker> getInvokerMap() {
        return invokerMap;
    }

    /**
     * 返回服务端正在执行的请求计数。
     *
     * @return {@code AtomicInteger} 类型的返回结果
     */
    public AtomicInteger getProcessingCount() {
        return processingCount;
    }

    /**
     * 该实现保留此回调入口，调用后直接返回。
     *
     * @param nettyChannel {@code AbstractChannel} 类型的 {@code nettyChannel}
     * @see com.alipay.sofa.rpc.server.ServerHandler#registerChannel
     */
    @Override
    public void registerChannel(AbstractChannel nettyChannel) {

    }

    /**
     * 该实现保留此回调入口，调用后直接返回。
     *
     * @param nettyChannel {@code AbstractChannel} 类型的 {@code nettyChannel}
     * @see com.alipay.sofa.rpc.server.ServerHandler#unRegisterChannel
     */
    @Override
    public void unRegisterChannel(AbstractChannel nettyChannel) {

    }

    /**
     * 通过{@code processingCount.incrementAndGet} 原子递增计数，
     * 通过{@code processingCount.decrementAndGet} 原子递减计数。
     *
     * Handle request from HTTP/1.1
     * 
     * @param request SofaRequest
     * @param ctx ChannelHandlerContext
     * @param keepAlive keepAlive
     */
    public void handleHttp1Request(SofaRequest request, ChannelHandlerContext ctx, boolean keepAlive) {
        Http1ServerTask task = new Http1ServerTask(this, request, ctx, keepAlive);

        processingCount.incrementAndGet();
        try {
            task.run();
        } catch (RejectedExecutionException e) {
            processingCount.decrementAndGet();
            throw e;
        }

    }

    /**
     * 通过{@code processingCount.incrementAndGet} 原子递增计数，
     * 通过{@code processingCount.decrementAndGet} 原子递减计数。
     *
     * Handle request from HTTP/2
     * 
     * @param streamId stream Id
     * @param request SofaRequest
     * @param ctx ChannelHandlerContext
     * @param encoder Http2ConnectionEncoder
     */
    public void handleHttp2Request(int streamId, SofaRequest request, ChannelHandlerContext ctx,
                                   Http2ConnectionEncoder encoder) {
        Http2ServerTask task = new Http2ServerTask(this, request, ctx, streamId, encoder);

        processingCount.incrementAndGet();
        try {
            task.run();
        } catch (RejectedExecutionException e) {
            processingCount.decrementAndGet();
            throw e;
        }
    }

    /**
     * 返回容器或文本是否为空的判断结果。
     *
     * @return 判断成立时返回 true
     */
    protected boolean isEmpty() {
        return invokerMap == null || invokerMap.isEmpty();
    }

    /**
     * 返回本地解析的反射方法。
     *
     * @param serviceName 供服务索引使用的名称
     * @param methodName 业务方法名
     * @return 解析出的本地反射方法
     */
    protected Method getMethod(String serviceName, String methodName) {
        return ReflectCache.getMethodCache(serviceName, methodName);
    }

    /**
     * Check service exists
     *
     * @param serviceName Service Name
     * @param methodName  Method name
     * @return if service and method exists, return true.
     */
    public boolean checkService(String serviceName, String methodName) {
        Invoker invoker = invokerMap.get(serviceName);
        return invoker instanceof ProviderProxyInvoker && getMethod(serviceName, methodName) != null;
    }

    /**
     * 返回业务线程池。
     *
     * @return {@code ThreadPoolExecutor} 类型的返回结果
     */
    public ThreadPoolExecutor getBizThreadPool() {
        return bizThreadPool;
    }

    /**
     * 设置业务线程池。
     *
     * @param bizThreadPool {@code ThreadPoolExecutor} 类型的 {@code bizThreadPool}
     * @return 当前对象，便于继续配置
     */
    public HttpServerHandler setBizThreadPool(ThreadPoolExecutor bizThreadPool) {
        this.bizThreadPool = bizThreadPool;
        return this;
    }
}