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
import com.alipay.sofa.rpc.common.utils.StringUtils;
import com.alipay.sofa.rpc.transport.SofaStreamObserver;
import com.alipay.sofa.rpc.utils.TripleExceptionUtils;
import com.google.protobuf.ByteString;
import io.grpc.stub.StreamObserver;
import triple.Response;

import java.util.concurrent.locks.ReentrantLock;

/**
 * 将 Triple 的单次或流式响应交还上层 Future 或观察者。 具体处理见{@link #onNext}、{@link #onError}。
 *
 * Response serialize stream handler.
 */
public class ResponseSerializeSofaStreamObserver<T> implements SofaStreamObserver<T> {

    private final StreamObserver<triple.Response> streamObserver;

    // ReentrantLock instead of synchronized to avoid virtual thread pinning (JDK 21+)
    private final ReentrantLock                   writeLock = new ReentrantLock();

    // volatile ensures safe publication when setSerializeType() is called from another thread
    /** 对象与传输字节之间的序列化器或其标识。 */
    private volatile Serializer                   serializer;

    /** 序列化方式的标识。 */
    private volatile String                       serializeType;

    /**
     * 构造时保存序列化方式的标识。
     *
     * @param streamObserver {@code StreamObserver} 类型的 {@code streamObserver}
     * @param serializeType 序列化方式的标识
     */
    public ResponseSerializeSofaStreamObserver(StreamObserver<triple.Response> streamObserver, String serializeType) {
        this.streamObserver = streamObserver;
        if (StringUtils.isNotBlank(serializeType)) {
            this.serializer = SerializerFactory.getSerializer(serializeType);
            this.serializeType = serializeType;
        }
    }

    // gRPC StreamObserver is not thread-safe, use ReentrantLock to avoid virtual thread pinning (JDK 21+)
    /**
     * 接收流中下一项数据，交给当前观察者处理。
     *
     * @param message {@code T} 类型的 {@code message}
     * @see com.alipay.sofa.rpc.transport.SofaStreamObserver#onNext
     */
    @Override
    public void onNext(T message) {
        Response.Builder builder = Response.newBuilder();
        builder.setType(message.getClass().getName());
        builder.setSerializeType(serializeType);
        builder.setData(ByteString.copyFrom(serializer.encode(message, null).array()));

        writeLock.lock();
        try {
            streamObserver.onNext(builder.build());
        } finally {
            writeLock.unlock();
        }
    }

    /**
     * 接收流已正常结束的通知。
     *
     * @see com.alipay.sofa.rpc.transport.SofaStreamObserver#onCompleted
     */
    @Override
    public void onCompleted() {
        writeLock.lock();
        try {
            streamObserver.onCompleted();
        } finally {
            writeLock.unlock();
        }
    }

    /**
     * 接收流或异步调用的失败原因并交给当前的错误处理。
     *
     * @param throwable 导致操作失败的异常
     * @see com.alipay.sofa.rpc.transport.SofaStreamObserver#onError
     */
    @Override
    public void onError(Throwable throwable) {
        writeLock.lock();
        try {
            streamObserver.onError(TripleExceptionUtils.asStatusRuntimeException(throwable));
        } finally {
            writeLock.unlock();
        }
    }

    /**
     * 设置序列化方式的标识。
     *
     * @param serializeType 序列化方式的标识
     */
    public void setSerializeType(String serializeType) {
        this.serializer = SerializerFactory.getSerializer(serializeType);
        this.serializeType = serializeType;
    }

}
