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
package com.alipay.sofa.rpc.hystrix;

import com.alipay.sofa.rpc.core.invoke.SofaResponseCallback;
import com.alipay.sofa.rpc.message.ResponseFuture;
import com.netflix.hystrix.HystrixCommand;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * 连接 Hystrix 的命令配置、失败现场或异步结果与 SOFARPC 调用链。
 * 具体处理见{@link #addListener}、{@link #addListeners}。
 *
 * the {@link Future}(from {@link HystrixCommand#queue()}) wrapper that can be used as a {@link ResponseFuture}
 *
 * @author <a href=mailto:scienjus@gmail.com>ScienJus</a>
 */
public class HystrixResponseFuture implements ResponseFuture {

    private Future delegate;

    public HystrixResponseFuture(Future delegate) {
        this.delegate = delegate;
    }

    /**
     * 此实现未提供该操作，调用时抛出 UnsupportedOperationException。
     *
     * @param sofaResponseCallback {@code SofaResponseCallback} 类型的 {@code sofaResponseCallback}
     * @return {@code ResponseFuture} 类型的返回结果
     * @see com.alipay.sofa.rpc.message.ResponseFuture#addListener
     */
    @Override
    public ResponseFuture addListener(SofaResponseCallback sofaResponseCallback) {
        throw new UnsupportedOperationException("addListener is not supported when using Hystrix");
    }

    /**
     * 此实现未提供该操作，调用时抛出 UnsupportedOperationException。
     *
     * @param list 列表
     * @return {@code ResponseFuture} 类型的返回结果
     * @see com.alipay.sofa.rpc.message.ResponseFuture#addListeners
     */
    @Override
    public ResponseFuture addListeners(List list) {
        throw new UnsupportedOperationException("addListeners is not supported when using Hystrix");
    }

    /**
     * 委托 {@code delegate.cancel} 处理并返回其结果。
     *
     * @param mayInterruptIfRunning 布尔值
     * @return 判断成立时返回 true
     */
    @Override
    public boolean cancel(boolean mayInterruptIfRunning) {
        return delegate.cancel(mayInterruptIfRunning);
    }

    /**
     * 返回任务是否已被取消。
     *
     * @return 判断成立时返回 true
     */
    @Override
    public boolean isCancelled() {
        return delegate.isCancelled();
    }

    /**
     * 返回异步操作是否已完成。
     *
     * @return 判断成立时返回 true
     */
    @Override
    public boolean isDone() {
        return delegate.isDone();
    }

    /**
     * 委托 {@code delegate.get} 处理并返回其结果。
     *
     * @return {@code Object} 类型的返回结果
     * @throws InterruptedException 等待过程中线程被中断
     * @throws ExecutionException 执行该操作时向调用方传播的异常
     */
    @Override
    public Object get() throws InterruptedException, ExecutionException {
        return delegate.get();
    }

    /**
     * 按 {@code timeout, unit} 从 {@code delegate} 取得对应条目。
     *
     * @param timeout 此操作的超时设置
     * @param unit {@code TimeUnit} 类型的 {@code unit}
     * @return {@code Object} 类型的返回结果
     * @throws InterruptedException 等待过程中线程被中断
     * @throws ExecutionException 执行该操作时向调用方传播的异常
     * @throws TimeoutException 执行该操作时向调用方传播的异常
     */
    @Override
    public Object get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
        return delegate.get(timeout, unit);
    }
}
