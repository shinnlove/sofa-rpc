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
package com.alipay.sofa.rpc.message.triple.stream;

import com.alipay.sofa.rpc.codec.Serializer;
import com.alipay.sofa.rpc.codec.SerializerFactory;
import com.alipay.sofa.rpc.core.exception.RpcErrorType;
import com.alipay.sofa.rpc.core.exception.SofaRpcException;
import com.alipay.sofa.rpc.transport.ByteArrayWrapperByteBuf;
import com.alipay.sofa.rpc.transport.SofaStreamObserver;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 将 Triple 的单次或流式响应交还上层 Future 或观察者。 具体处理见{@link #onNext}、{@link #onError}。
 *
 * ClientStreamObserverAdapter.
 */
public class ClientStreamObserverAdapter implements StreamObserver<triple.Response> {

    public static final Logger               LOGGER = LoggerFactory.getLogger(ClientStreamObserverAdapter.class);

    private final SofaStreamObserver<Object> sofaStreamObserver;

    /** 对象与传输字节之间的序列化器或其标识。 */
    private final Serializer                 serializer;

    private volatile Class<?>                returnType;

    /** 解析类型使用的类加载器。 */
    private final ClassLoader                classLoader;

    /**
     * 构造时保存解析类型使用的类加载器。
     *
     * Instantiates a new triple stream invoker callback adapter.
     *
     * @param sofaStreamObserver stream callback
     * @param serializeType serialize type
     * @param classLoader Classloader of the rpc calling thread
     */
    public ClientStreamObserverAdapter(SofaStreamObserver<Object> sofaStreamObserver, byte serializeType,
                                       ClassLoader classLoader) {
        this.sofaStreamObserver = sofaStreamObserver;
        this.serializer = SerializerFactory.getSerializer(serializeType);
        this.classLoader = classLoader;
    }

    /**
     * 接收流中下一项数据，交给当前观察者处理。
     *
     * @param response 本次调用的响应
     */
    @Override
    public void onNext(triple.Response response) {
        byte[] responseData = response.getData().toByteArray();
        Object appResponse;
        String returnTypeName = response.getType();
        if (responseData != null && responseData.length > 0) {
            ClassLoader oldClassloader = Thread.currentThread().getContextClassLoader();
            try {
                Thread.currentThread().setContextClassLoader(classLoader);
                if (returnType == null && !returnTypeName.isEmpty()) {
                    returnType = Class.forName(returnTypeName, true, classLoader);
                }
                appResponse = serializer.decode(new ByteArrayWrapperByteBuf(responseData), returnType, null);
                sofaStreamObserver.onNext(appResponse);
            } catch (ClassNotFoundException e) {
                LOGGER.error("Can not find return type :" + returnType, e);
                throw new SofaRpcException(RpcErrorType.CLIENT_DESERIALIZE, "Can not find return type :" + returnType,
                    e);
            } finally {
                Thread.currentThread().setContextClassLoader(oldClassloader);
            }
        }
    }

    /**
     * 接收流或异步调用的失败原因并交给当前的错误处理。
     *
     * @param t 调用或处理阶段的异常
     */
    @Override
    public void onError(Throwable t) {
        ClassLoader oldClassloader = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(classLoader);
            sofaStreamObserver.onError(t);
        } finally {
            Thread.currentThread().setContextClassLoader(oldClassloader);
        }
    }

    /**
     * 接收流已正常结束的通知。
     */
    @Override
    public void onCompleted() {
        ClassLoader oldClassloader = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(classLoader);
            sofaStreamObserver.onCompleted();
        } finally {
            Thread.currentThread().setContextClassLoader(oldClassloader);
        }
    }
}
