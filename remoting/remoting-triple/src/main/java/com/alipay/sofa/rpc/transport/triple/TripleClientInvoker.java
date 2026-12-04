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

import com.alipay.sofa.rpc.client.ProviderInfo;
import com.alipay.sofa.rpc.codec.Serializer;
import com.alipay.sofa.rpc.codec.SerializerFactory;
import com.alipay.sofa.rpc.common.RpcConstants;
import com.alipay.sofa.rpc.common.utils.ClassLoaderUtils;
import com.alipay.sofa.rpc.common.utils.StringUtils;
import com.alipay.sofa.rpc.config.ConsumerConfig;
import com.alipay.sofa.rpc.context.BaggageResolver;
import com.alipay.sofa.rpc.context.RpcInternalContext;
import com.alipay.sofa.rpc.context.RpcInvokeContext;
import com.alipay.sofa.rpc.context.RpcRuntimeContext;
import com.alipay.sofa.rpc.core.exception.RpcErrorType;
import com.alipay.sofa.rpc.core.exception.SofaRpcException;
import com.alipay.sofa.rpc.core.invoke.SofaResponseCallback;
import com.alipay.sofa.rpc.core.request.SofaRequest;
import com.alipay.sofa.rpc.core.response.SofaResponse;
import com.alipay.sofa.rpc.event.ClientAsyncReceiveEvent;
import com.alipay.sofa.rpc.event.ClientEndInvokeEvent;
import com.alipay.sofa.rpc.event.EventBus;
import com.alipay.sofa.rpc.filter.FilterChain;
import com.alipay.sofa.rpc.log.Logger;
import com.alipay.sofa.rpc.log.LoggerFactory;
import com.alipay.sofa.rpc.message.ResponseFuture;
import com.alipay.sofa.rpc.message.triple.TripleResponseFuture;
import com.alipay.sofa.rpc.message.triple.stream.ClientStreamObserverAdapter;
import com.alipay.sofa.rpc.transport.ByteArrayWrapperByteBuf;
import com.alipay.sofa.rpc.transport.SofaStreamObserver;
import com.alipay.sofa.rpc.utils.SofaProtoUtils;
import com.alipay.sofa.rpc.utils.TripleExceptionUtils;
import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ClientCall;
import io.grpc.MethodDescriptor;
import io.grpc.Status;
import io.grpc.protobuf.ProtoUtils;
import io.grpc.stub.ClientCalls;
import io.grpc.stub.StreamObserver;
import triple.Request;
import triple.Response;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

import static com.alipay.sofa.rpc.common.RpcConstants.SERIALIZE_HESSIAN2;
import static com.alipay.sofa.rpc.constant.TripleConstant.UNIQUE_ID;
import static com.alipay.sofa.rpc.utils.SofaProtoUtils.checkIfUseGeneric;
import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 * 适配 Triple 客户端的调用或通道生命周期，在 RPC 请求与 gRPC 通道之间传递数据。
 * 具体处理见{@link #asyncInvoke}、{@link #processSuccess}。
 *
 * Invoker for Grpc
 *
 * @author LiangEn.LiWei; Yanqiang Oliver Luan (neokidd)
 * @date 2018.12.15 7:06 PM
 */
public class TripleClientInvoker implements TripleInvoker {
    private final static Logger LOGGER = LoggerFactory.getLogger(TripleClientInvoker.class);

    private final static String DEFAULT_SERIALIZATION = SERIALIZE_HESSIAN2;

    /** 承载数据读写的底层通道。 */
    protected Channel channel;

    /** 当前服务引用的消费者配置。 */
    protected ConsumerConfig consumerConfig;

    /** 候选或已经选中的提供方实例。 */
    protected ProviderInfo providerInfo;

    protected Method sofaStub;

    protected boolean useGeneric;

    /** 对象与传输字节之间的序列化器或其标识。 */
    private Serializer serializer;

    /** 编码请求与响应使用的序列化格式。 */
    private String     serialization;

    private final Map<String, Method> methodMap = new ConcurrentHashMap<>();

    /**
     * Method call type (Full method name - Streaming call type)
     * Since gRPC does not support method overload, each method here will only represent a single call type.
     */
    private Map<String, String> methodCallType;

    /**
     * 构造时保存承载数据读写的底层通道和当前服务引用的消费者配置。
     *
     * @param consumerConfig 当前服务引用的消费者配置
     * @param providerInfo 候选或已经选中的提供方实例
     * @param channel 承载数据读写的底层通道
     */
    public TripleClientInvoker(ConsumerConfig consumerConfig, ProviderInfo providerInfo, Channel channel) {
        this.channel = channel;
        this.consumerConfig = consumerConfig;
        this.providerInfo = providerInfo;

        useGeneric = checkIfUseGeneric(consumerConfig);
        cacheCommonData(consumerConfig);

        if (!useGeneric) {
            Class enclosingClass = consumerConfig.getProxyClass().getEnclosingClass();
            try {
                sofaStub = enclosingClass.getDeclaredMethod("getSofaStub", Channel.class, CallOptions.class, int.class);
            } catch (NoSuchMethodException e) {
                LOGGER.error("getSofaStub not found in enclosingClass: {}", enclosingClass.getName());
            }
        } else {
            methodCallType = SofaProtoUtils.cacheStreamCallType(consumerConfig.getProxyClass());
        }
    }

    /**
     * 预先保存这个服务引用在各次调用之间可以复用的请求信息。
     *
     * @param consumerConfig 当前服务引用的消费者配置
     */
    private void cacheCommonData(ConsumerConfig consumerConfig) {
        String serialization = consumerConfig.getSerialization();
        if (StringUtils.isBlank(serialization)) {
            serialization = getDefaultSerialization();
        }
        this.serialization = serialization;
        this.serializer = SerializerFactory.getSerializer(serialization);
    }

    /**
     * 返回缺省序列化格式或其实现。
     *
     * @return 文本值
     */
    protected String getDefaultSerialization() {
        return DEFAULT_SERIALIZATION;
    }

    /**
     * 相关处理见{@link #stubCall}、{@link #genericUnaryCall}。
     *
     * @param sofaRequest RPC 请求
     * @param timeout 此操作的超时设置
     * @return 携带业务结果或错误信息的 RPC 响应
     * @throws Exception 执行该操作时向调用方传播的异常
     * @see com.alipay.sofa.rpc.transport.triple.TripleInvoker#invoke
     */
    @Override
    public SofaResponse invoke(SofaRequest sofaRequest, int timeout)
            throws Exception {
        if (!useGeneric) {
            return stubCall(sofaRequest, timeout);
        }

        String streamType = methodCallType.get(sofaRequest.getMethod().getName());
        MethodDescriptor.MethodType callType = SofaProtoUtils.mapGrpcCallType(streamType);
        switch (callType) {
            case UNARY:
                return genericUnaryCall(sofaRequest, timeout);
            case BIDI_STREAMING:
                return genericBinaryStreamCall(sofaRequest, timeout);
            case CLIENT_STREAMING:
                return genericClientStreamCall(sofaRequest, timeout);
            case SERVER_STREAMING:
                return genericServerStreamCall(sofaRequest, timeout);
            default:
                throw new SofaRpcException(RpcErrorType.CLIENT_CALL_TYPE, "Unknown stream call type:" + callType);
        }
    }

    /**
     * 将处理交给{@link #buildCustomCallOptions}。
     *
     * @param sofaRequest RPC 请求
     * @param timeout 此操作的超时设置
     * @return 携带业务结果或错误信息的 RPC 响应
     * @throws Exception 执行该操作时向调用方传播的异常
     */
    private SofaResponse stubCall(SofaRequest sofaRequest, int timeout) throws Exception {
        SofaResponse sofaResponse = new SofaResponse();
        Object stub = sofaStub.invoke(null, channel, buildCustomCallOptions(sofaRequest, timeout),
                timeout);
        final Method method = sofaRequest.getMethod();
        Object appResponse = method.invoke(stub, sofaRequest.getMethodArgs());
        sofaResponse.setAppResponse(appResponse);
        return sofaResponse;
    }

    /**
     * 将处理交给{@link #buildCustomCallOptions}。
     *
     * @param sofaRequest RPC 请求
     * @param timeout 此操作的超时设置
     * @return 携带业务结果或错误信息的 RPC 响应
     */
    private SofaResponse genericUnaryCall(SofaRequest sofaRequest, int timeout) {
        MethodDescriptor methodDescriptor = getMethodDescriptor(sofaRequest);
        Request request = SofaProtoUtils.buildRequest(sofaRequest.getMethodArgSigs(), sofaRequest.getMethodArgs(), serialization, serializer, 0);
        Response response = (Response) ClientCalls.blockingUnaryCall(channel, methodDescriptor,
                buildCustomCallOptions(sofaRequest, timeout), request);

        SofaResponse sofaResponse = new SofaResponse();
        byte[] responseData = response.getData().toByteArray();
        Class returnType = sofaRequest.getMethod().getReturnType();
        if (returnType != void.class) {
            if (responseData != null && responseData.length > 0) {
                Serializer responseSerializer = SerializerFactory.getSerializer(response.getSerializeType());
                Object appResponse = responseSerializer.decode(new ByteArrayWrapperByteBuf(responseData), returnType, null);
                sofaResponse.setAppResponse(appResponse);
            }
        }
        return sofaResponse;
    }

    /**
     * 相关处理见{@link #buildCustomCallOptions}、{@link #rebuildTrueRequestArgSigs}。
     *
     * @param sofaRequest RPC 请求
     * @param timeout 此操作的超时设置
     * @return 携带业务结果或错误信息的 RPC 响应
     */
    private SofaResponse genericBinaryStreamCall(SofaRequest sofaRequest, int timeout) {
        SofaStreamObserver sofaStreamObserver = (SofaStreamObserver) sofaRequest.getMethodArgs()[0];

        MethodDescriptor<Request, Response> methodDescriptor = getMethodDescriptor(sofaRequest);
        ClientCall<Request, Response> call = channel.newCall(methodDescriptor, buildCustomCallOptions(sofaRequest, timeout));

        StreamObserver<Request> observer = ClientCalls.asyncBidiStreamingCall(
                call,
                new ClientStreamObserverAdapter(
                        sofaStreamObserver,
                        sofaRequest.getSerializeType(),
                        ClassLoaderUtils.getCurrentClassLoader()
                )
        );
        // gRPC StreamObserver is not thread-safe, use ReentrantLock to avoid virtual thread pinning (JDK 21+)
        final ReentrantLock writeLock = new ReentrantLock();
        SofaStreamObserver<Request> handler = new SofaStreamObserver() {
            @Override
            public void onNext(Object message) {
                Object[] args = new Object[]{message};
                Request req = SofaProtoUtils.buildRequest(rebuildTrueRequestArgSigs(args), args, serialization, serializer, 0);
                writeLock.lock();
                try {
                    observer.onNext(req);
                } finally {
                    writeLock.unlock();
                }
            }

            @Override
            public void onCompleted() {
                writeLock.lock();
                try {
                    observer.onCompleted();
                } finally {
                    writeLock.unlock();
                }
            }

            @Override
            public void onError(Throwable throwable) {
                writeLock.lock();
                try {
                    observer.onError(TripleExceptionUtils.asStatusRuntimeException(throwable));
                } finally {
                    writeLock.unlock();
                }
            }
        };
        SofaResponse sofaResponse = new SofaResponse();
        sofaResponse.setAppResponse(handler);
        return sofaResponse;
    }

    /**
     * 将处理交给{@link #genericBinaryStreamCall}。
     *
     * @param sofaRequest RPC 请求
     * @param timeout 此操作的超时设置
     * @return 携带业务结果或错误信息的 RPC 响应
     */
    private SofaResponse genericClientStreamCall(SofaRequest sofaRequest, int timeout) {
        return genericBinaryStreamCall(sofaRequest, timeout);
    }

    /**
     * 将处理交给{@link #buildCustomCallOptions}。
     *
     * @param sofaRequest RPC 请求
     * @param timeout 此操作的超时设置
     * @return 携带业务结果或错误信息的 RPC 响应
     */
    private SofaResponse genericServerStreamCall(SofaRequest sofaRequest, int timeout) {
        SofaStreamObserver sofaStreamObserver = (SofaStreamObserver) sofaRequest.getMethodArgs()[sofaRequest.getMethodArgs().length - 1];

        MethodDescriptor<Request, Response> methodDescriptor = getMethodDescriptor(sofaRequest);
        ClientCall<Request, Response> call = channel.newCall(methodDescriptor, buildCustomCallOptions(sofaRequest, timeout));

        Request req = SofaProtoUtils.buildRequest(sofaRequest.getMethodArgSigs(), sofaRequest.getMethodArgs(), serialization, serializer, 1);

        ClientStreamObserverAdapter responseObserver = new ClientStreamObserverAdapter(sofaStreamObserver, sofaRequest.getSerializeType(), ClassLoaderUtils.getCurrentClassLoader());

        ClientCalls.asyncServerStreamingCall(call, req, responseObserver);

        return new SofaResponse();
    }

    /**
     * Build arg sigs for stream calls.
     *
     * @param requestArgs request args
     * @return arg sigs, arg.getClass().getName().
     */
    private String[] rebuildTrueRequestArgSigs(Object[] requestArgs) {
        String[] classes = new String[requestArgs.length];
        for (int k = 0; k < requestArgs.length; k++) {
            if (requestArgs[k] != null) {
                classes[k] = requestArgs[k].getClass().getName();
            } else {
                classes[k] = void.class.getName();
            }
        }
        return classes;
    }

    /**
     * 相关处理见{@link #buildCustomCallOptions}、{@link #processSuccess}。
     *
     * @param sofaRequest RPC 请求
     * @param timeout 此操作的超时设置
     * @return {@code ResponseFuture} 类型的返回结果
     * @throws Exception 执行该操作时向调用方传播的异常
     * @see com.alipay.sofa.rpc.transport.triple.TripleInvoker#asyncInvoke
     */
    @Override
    public ResponseFuture asyncInvoke(SofaRequest sofaRequest, int timeout) throws Exception {
        SofaResponseCallback sofaResponseCallback = sofaRequest.getSofaResponseCallback();
        TripleResponseFuture future = new TripleResponseFuture(sofaRequest, timeout);

        ClassLoader currentClassLoader = ClassLoaderUtils.getCurrentClassLoader();
        RpcInternalContext context = RpcInternalContext.getContext();

        if (!useGeneric) {
            Method m = methodMap.get(sofaRequest.getMethodName());
            if (m == null) {
                synchronized (this) {
                    m = methodMap.get(sofaRequest.getMethodName());
                    if (m == null) {
                        Class<?> clazz = Class.forName(sofaRequest.getInterfaceName());
                        Method[] declaredMethods = clazz.getDeclaredMethods();
                        for (Method tempM : declaredMethods) {
                            if (StringUtils.equals(tempM.getName(), sofaRequest.getMethodName()) && tempM.getParameterCount() == 2
                                    && StringUtils.equals(tempM.getParameterTypes()[1].getCanonicalName(), StreamObserver.class.getCanonicalName())) {
                                m = tempM;
                                methodMap.put(sofaRequest.getMethodName(), m);
                                break;
                            }
                        }
                    }
                }
            }
            Object stub = sofaStub.invoke(null, channel, buildCustomCallOptions(sofaRequest, timeout), timeout);
            m.invoke(stub, sofaRequest.getMethodArgs()[0], new StreamObserver<Object>() {
                @Override
                public void onNext(Object o) {
                    processSuccess(false, context, sofaRequest, o, sofaResponseCallback, future, currentClassLoader);
                }

                @Override
                public void onError(Throwable throwable) {
                    processError(context, sofaRequest, throwable, sofaResponseCallback, future, currentClassLoader);
                }

                @Override
                public void onCompleted() {

                }
            });
        } else {
            MethodDescriptor methodDescriptor = getMethodDescriptor(sofaRequest);
            Request request = SofaProtoUtils.buildRequest(sofaRequest.getMethodArgSigs(), sofaRequest.getMethodArgs(), serialization, serializer, 0);
            ClientCalls.asyncUnaryCall(channel.newCall(methodDescriptor, buildCustomCallOptions(sofaRequest, timeout)), request, new StreamObserver<Object>() {
                @Override
                public void onNext(Object o) {
                    processSuccess(true, context, sofaRequest, o, sofaResponseCallback, future, currentClassLoader);
                }

                @Override
                public void onError(Throwable throwable) {
                    processError(context, sofaRequest, throwable, sofaResponseCallback, future, currentClassLoader);
                }

                @Override
                public void onCompleted() {

                }
            });
        }
        return future;
    }

    /**
     * 相关处理见{@link #pickupBaggage}、{@link #recordClientElapseTime}。
     *
     * @param needDecode 布尔值
     * @param context {@code RpcInternalContext} 类型的 {@code context}
     * @param sofaRequest RPC 请求
     * @param o {@code Object} 类型的 {@code o}
     * @param sofaResponseCallback {@code SofaResponseCallback} 类型的 {@code sofaResponseCallback}
     * @param future 等待本次异步操作结果的凭据
     * @param classLoader 解析类型使用的类加载器
     */
    private void processSuccess(boolean needDecode, RpcInternalContext context, SofaRequest sofaRequest, Object o, SofaResponseCallback sofaResponseCallback, TripleResponseFuture future, ClassLoader classLoader) {
        ClassLoader oldCl = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(classLoader);
            RpcInternalContext.setContext(context);

            SofaResponse sofaResponse = new SofaResponse();
            sofaResponse.setAppResponse(o);
            if (EventBus.isEnable(ClientAsyncReceiveEvent.class)) {
                EventBus.post(new ClientAsyncReceiveEvent(consumerConfig, providerInfo,
                        sofaRequest, sofaResponse, null));
            }

            pickupBaggage(context, sofaResponse);

            // do async filter after respond server
            FilterChain chain = consumerConfig.getConsumerBootstrap().getCluster().getFilterChain();
            if (chain != null) {
                chain.onAsyncResponse(consumerConfig, sofaRequest, sofaResponse, null);
            }

            recordClientElapseTime(context);

            if (EventBus.isEnable(ClientEndInvokeEvent.class)) {
                EventBus.post(new ClientEndInvokeEvent(sofaRequest, sofaResponse, null));
            }

            Object appResponse = o;
            if (needDecode) {
                Response response = (Response) o;
                byte[] responseData = response.getData().toByteArray();
                Class returnType = sofaRequest.getMethod().getReturnType();
                if (returnType != void.class) {
                    if (responseData != null && responseData.length > 0) {
                        Serializer responseSerializer = SerializerFactory.getSerializer(response.getSerializeType());
                        appResponse = responseSerializer.decode(new ByteArrayWrapperByteBuf(responseData), returnType, null);
                    }
                }
            }

            if (sofaResponseCallback != null) {
                sofaResponseCallback.onAppResponse(appResponse, sofaRequest.getMethodName(), sofaRequest);
            } else {
                future.setSuccess(appResponse);
            }
        } finally {
            Thread.currentThread().setContextClassLoader(oldCl);
            RpcInvokeContext.removeContext();
            RpcInternalContext.removeAllContext();
        }
    }

    /**
     * 将处理交给{@link #recordClientElapseTime}。
     *
     * @param context {@code RpcInternalContext} 类型的 {@code context}
     * @param sofaRequest RPC 请求
     * @param throwable 导致操作失败的异常
     * @param sofaResponseCallback {@code SofaResponseCallback} 类型的 {@code sofaResponseCallback}
     * @param future 等待本次异步操作结果的凭据
     * @param classLoader 解析类型使用的类加载器
     */
    private void processError(RpcInternalContext context, SofaRequest sofaRequest, Throwable throwable, SofaResponseCallback sofaResponseCallback, TripleResponseFuture future, ClassLoader classLoader) {
        ClassLoader oldCl = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(classLoader);
            RpcInternalContext.setContext(context);

            if (EventBus.isEnable(ClientAsyncReceiveEvent.class)) {
                EventBus.post(new ClientAsyncReceiveEvent(consumerConfig, providerInfo,
                        sofaRequest, null, throwable));
            }

            // do async filter after respond server
            FilterChain chain = consumerConfig.getConsumerBootstrap().getCluster().getFilterChain();
            if (chain != null) {
                chain.onAsyncResponse(consumerConfig, sofaRequest, null, throwable);
            }

            recordClientElapseTime(context);

            if (EventBus.isEnable(ClientEndInvokeEvent.class)) {
                EventBus.post(new ClientEndInvokeEvent(sofaRequest, null, throwable));
            }

            if (sofaResponseCallback != null) {
                Status status = Status.fromThrowable(throwable);
                if (status.getCode() == Status.Code.UNKNOWN) {
                    sofaResponseCallback.onAppException(throwable, sofaRequest.getMethodName(), sofaRequest);
                } else {
                    sofaResponseCallback.onSofaException(new SofaRpcException(RpcErrorType.UNKNOWN, status.getCause()), sofaRequest.getMethodName(), sofaRequest);
                }
            } else {
                future.setFailure(throwable);
            }
        } finally {
            Thread.currentThread().setContextClassLoader(oldCl);
            RpcInvokeContext.removeContext();
            RpcInternalContext.removeAllContext();
        }
    }

    /**
     * 记录客户端调用阶段消耗的时间，供后续诊断或追踪读取。
     *
     * @param context {@code RpcInternalContext} 类型的 {@code context}
     */
    protected void recordClientElapseTime(RpcInternalContext context) {
        if (context != null) {
            Long startTime = (Long) context.removeAttachment(RpcConstants.INTERNAL_KEY_CLIENT_SEND_TIME);
            if (startTime != null) {
                context.setAttachment(RpcConstants.INTERNAL_KEY_CLIENT_ELAPSE, RpcRuntimeContext.now() - startTime);
            }
        }
    }

    /**
     * 从调用上下文提取随请求传播的数据。
     *
     * @param context {@code RpcInternalContext} 类型的 {@code context}
     * @param response 本次调用的响应
     */
    protected void pickupBaggage(RpcInternalContext context, SofaResponse response) {
        if (RpcInvokeContext.isBaggageEnable()) {
            RpcInvokeContext old = null;
            RpcInvokeContext newContext = null;
            if (context != null) {
                old = (RpcInvokeContext) context.getAttachment(RpcConstants.HIDDEN_KEY_INVOKE_CONTEXT);
            }
            if (old != null) {
                RpcInvokeContext.setContext(old);
            }
            newContext = RpcInvokeContext.getContext();
            BaggageResolver.pickupFromResponse(newContext, response);

            if (old != null) {
                old.getAllResponseBaggage().putAll(newContext.getAllResponseBaggage());
                old.getAllRequestBaggage().putAll(newContext.getAllRequestBaggage());
            }

        }
    }

    private MethodDescriptor<Request, Response> getMethodDescriptor(SofaRequest sofaRequest) {
        String serviceName = sofaRequest.getInterfaceName();
        String methodName = sofaRequest.getMethodName();
        MethodDescriptor.Marshaller<?> requestMarshaller = ProtoUtils.marshaller(Request.getDefaultInstance());
        MethodDescriptor.Marshaller<?> responseMarshaller = ProtoUtils.marshaller(Response.getDefaultInstance());
        String fullMethodName = generateFullMethodName(serviceName, methodName);

        MethodDescriptor.Builder builder = MethodDescriptor
                .newBuilder()
                .setFullMethodName(fullMethodName)
                .setSampledToLocalTracing(true)
                .setRequestMarshaller((MethodDescriptor.Marshaller<Object>) requestMarshaller)
                .setResponseMarshaller((MethodDescriptor.Marshaller<Object>) responseMarshaller);

        String streamType = methodCallType.get(sofaRequest.getMethod().getName());
        MethodDescriptor.MethodType callType = SofaProtoUtils.mapGrpcCallType(streamType);
        builder.setType(callType);
        return builder.build();
    }

    /**
     * set some custom info
     *
     * @param sofaRequest
     * @param timeout
     * @return
     */
    protected CallOptions buildCustomCallOptions(SofaRequest sofaRequest, int timeout) {
        CallOptions tripleCallOptions = CallOptions.DEFAULT;
        final String target = consumerConfig.getParameter("interworking.target");
        if (StringUtils.isNotBlank(target)) {
            tripleCallOptions = tripleCallOptions.withAuthority(target);
        }
        if (timeout >= 0) {
            tripleCallOptions = tripleCallOptions.withDeadlineAfter(timeout, TimeUnit.MILLISECONDS);
        }
        if (StringUtils.isNotBlank(consumerConfig.getUniqueId())) {
            tripleCallOptions = tripleCallOptions.withOption(UNIQUE_ID, consumerConfig.getUniqueId());
        }
        return tripleCallOptions;
    }
}