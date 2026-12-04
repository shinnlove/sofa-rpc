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
package com.alipay.sofa.rpc.message.bolt;

import com.alipay.sofa.rpc.core.invoke.SofaResponseCallback;
import com.alipay.sofa.rpc.core.request.SofaRequest;
import com.alipay.sofa.rpc.message.AbstractResponseFuture;

import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * 将底层 Bolt 返回的异步凭据适配到 SOFARPC 的 ResponseFuture 约定。
 * 实现入口见{@link #addListener}、{@link #addListeners}。
 *
 * Future of bolt.
 *
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 */
public class BoltResponseFuture<V> extends AbstractResponseFuture<V> {

    /**
     * sofa请求
     */
    protected final SofaRequest request;

    /**
     * 构造函数
     */
    public BoltResponseFuture(SofaRequest request, int timeout) {
        super(timeout);
        this.request = request;
    }

    @Override
    protected V getNow() throws ExecutionException {
        if (cause != null) {
            throw new ExecutionException(cause);
        } else {
            return (V) result;
        }
    }

    /**
     * 该实现保留此回调入口，调用后直接返回。
     *
     * @param result {@code Object} 类型的 {@code result}
     * @see com.alipay.sofa.rpc.message.AbstractResponseFuture#releaseIfNeed
     */
    @Override
    protected void releaseIfNeed(Object result) {

    }

    /**
     * 此实现未提供该操作，调用时抛出 UnsupportedOperationException。
     *
     * @param list 列表
     * @return {@code BoltResponseFuture} 类型的返回结果
     * @see com.alipay.sofa.rpc.message.ResponseFuture#addListeners
     */
    @Override
    public BoltResponseFuture addListeners(List<SofaResponseCallback> list) {
        throw new UnsupportedOperationException("Not supported, Please use callback function");
    }

    /**
     * 此实现未提供该操作，调用时抛出 UnsupportedOperationException。
     *
     * @param sofaResponseCallback {@code SofaResponseCallback} 类型的 {@code sofaResponseCallback}
     * @return {@code BoltResponseFuture} 类型的返回结果
     * @see com.alipay.sofa.rpc.message.ResponseFuture#addListener
     */
    @Override
    public BoltResponseFuture addListener(SofaResponseCallback sofaResponseCallback) {
        throw new UnsupportedOperationException("Not supported, Please use callback function");
    }

    /**
     * 该实现保留此回调入口，调用后直接返回。
     *
     * @see com.alipay.sofa.rpc.message.AbstractResponseFuture#notifyListeners
     */
    @Override
    public void notifyListeners() {
    }
}
