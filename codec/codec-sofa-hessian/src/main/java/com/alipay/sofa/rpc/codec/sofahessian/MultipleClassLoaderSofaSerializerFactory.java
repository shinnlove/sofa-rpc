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
package com.alipay.sofa.rpc.codec.sofahessian;

import com.caucho.hessian.io.Deserializer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 在 Hessian 类型解析时管理类加载器选择，适配应用隔离或泛化调用场景。
 * 具体处理见{@link #putDeserializerToCachedType}。
 *
 * 适配多ClassLoader环境，可切换业务的ClassLoader
 *
 * @author <a href=mailto:hongwei.yhw@antfin.com>HongWei Yi</a>
 */
public class MultipleClassLoaderSofaSerializerFactory extends SingleClassLoaderSofaSerializerFactory {

    private final ConcurrentMap<String, ConcurrentMap<ClassLoader, Deserializer>> cachedTypeDeserializerMap = new ConcurrentHashMap<String, ConcurrentMap<ClassLoader, Deserializer>>();

    /**
     * 按类型名找到各加载器的反序列化器映射，再取当前加载器适用的实例。
     *
     * @param type 对象或消息的类型标识
     * @return {@code Deserializer} 类型的返回结果
     * @see com.alipay.sofa.rpc.codec.sofahessian.SingleClassLoaderSofaSerializerFactory#getDeserializerFromCachedType
     */
    @Override
    protected Deserializer getDeserializerFromCachedType(String type) {
        Map<ClassLoader, Deserializer> map = cachedTypeDeserializerMap.get(type);
        if (map == null) {
            return null;
        }

        return map.get(Thread.currentThread().getContextClassLoader());
    }

    /**
     * 通过{@code cachedTypeDeserializerMap.putIfAbsent} 仅在键尚未登记时写入，
     * 通过{@code concurrentMap.put} 写入键值映射。
     *
     * @param type 对象或消息的类型标识
     * @param deserializer {@code Deserializer} 类型的 {@code deserializer}
     * @see com.alipay.sofa.rpc.codec.sofahessian.SingleClassLoaderSofaSerializerFactory#putDeserializerToCachedType
     */
    @Override
    protected void putDeserializerToCachedType(String type, Deserializer deserializer) {

        ConcurrentMap<ClassLoader, Deserializer> concurrentMap = cachedTypeDeserializerMap
            .get(type);

        if (concurrentMap == null) {
            ConcurrentMap<ClassLoader, Deserializer> newMap = new ConcurrentHashMap<ClassLoader, Deserializer>();
            concurrentMap = cachedTypeDeserializerMap.putIfAbsent(type, newMap);
            if (concurrentMap == null) {
                concurrentMap = newMap;
            }
        }

        concurrentMap.put(Thread.currentThread().getContextClassLoader(), deserializer);
    }
}
