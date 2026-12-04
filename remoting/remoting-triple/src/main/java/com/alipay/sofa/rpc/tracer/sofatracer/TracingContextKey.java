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
package com.alipay.sofa.rpc.tracer.sofatracer;

import com.alipay.sofa.rpc.core.request.SofaRequest;
import io.grpc.Context;
import io.grpc.Metadata;
import io.opentracing.Span;
import io.opentracing.SpanContext;

/**
 * 维护 Triple 的元数据约定，并在进出站拦截阶段传递请求头、标记或上下文。
 * 具体处理见{@link #activeSpanContext}、{@link #activeSpan}。
 */
public class TracingContextKey {

    public static final String                    KEY_NAME              = "io.opentracing.active-span";
    public static final String                    KEY_CONTEXT_NAME      = "io.opentracing.active-span-context";

    /** 当前操作所用的键或值。 */
    private static final Context.Key<Span>        key                   = Context.key(KEY_NAME);
    private static final Context.Key<SpanContext> keyContext            = Context.key(KEY_CONTEXT_NAME);
    public static final String                    KEY_SOFA_REQUEST_NAME = "io.opentracing.sofa-request";
    private static final Context.Key<SofaRequest> keySofaRequest        = Context.key(KEY_SOFA_REQUEST_NAME);
    private static final Context.Key<Metadata>    keyMetadata           = Context.key("io.opentracing.metadata");
    public static final String                    KEY_TRIPLE_USER_ID    = "io.opentracing.tri-user-id";
    private static final Context.Key<String>      keyUserId             = Context.key(KEY_TRIPLE_USER_ID);

    /**
     * 委托 {@code key.get} 处理并返回其结果。
     *
     * Retrieves the active span.
     *
     * @return the active span for the current request
     */
    public static Span activeSpan() {
        return key.get();
    }

    /**
     * 返回当前操作所用的键或值。
     *
     * Retrieves the span key.
     *
     * @return the OpenTracing context key
     */
    public static Context.Key<Span> getKey() {
        return key;
    }

    /**
     * Retrieves the span context key.
     *
     * @return the OpenTracing context key for span context
     */
    public static Context.Key<SpanContext> getSpanContextKey() {
        return keyContext;
    }

    /**
     * 委托 {@code keyContext.get} 处理并返回其结果。
     *
     * @return {@code SpanContext} 类型的返回结果
     */
    public static SpanContext activeSpanContext() {
        return keyContext.get();
    }

    public static Context.Key<SofaRequest> getKeySofaRequest() {
        return keySofaRequest;
    }

    public static Context.Key<Metadata> getKeyMetadata() {
        return keyMetadata;
    }

    public static Context.Key<String> getKeyUserId() {
        return keyUserId;
    }
}
