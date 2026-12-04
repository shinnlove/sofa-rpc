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
package com.alipay.sofa.rpc.core.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * 封装框架内部使用的映射或集合操作，使共享数据按相应容器的约定访问。
 * 具体处理见{@link #merge}、{@link #computeIfPresent}。
 * @author zhaowang
 * @version : SafeConcurrentHashMap.java, v 0.1 2021年12月16日 3:19 下午 zhaowang
 */
public class SafeConcurrentHashMap<K, V> extends ConcurrentHashMap<K, V> {

    /**
     * 将处理交给{@link #get}。
     *
     * @param key 当前操作所用的键或值
     * @param value 当前操作所用的键或值
     * @return {@code V} 类型的返回结果
     */
    @Override
    public V putIfAbsent(K key, V value) {
        if (key != null && value != null) {
            return super.putIfAbsent(key, value);
        }
        return get(key);
    }

    /**
     * 将处理交给{@link #get}。
     *
     * @param key 当前操作所用的键或值
     * @param value 当前操作所用的键或值
     * @return {@code V} 类型的返回结果
     */
    @Override
    public V put(K key, V value) {
        if (key != null && value != null) {
            return super.put(key, value);
        }
        return get(key);
    }

    /**
     * 将处理交给{@link #put}。
     *
     * @param m 键值映射
     */
    @Override
    public void putAll(Map<? extends K, ? extends V> m) {
        for (Map.Entry<? extends K, ? extends V> e : m.entrySet())
            put(e.getKey(), e.getValue());
    }

    @Override
    public V get(Object key) {
        if (key == null) {
            return null;
        }
        return super.get(key);
    }

    /**
     * 通过{@code super.computeIfAbsent} 按键延迟创建缺失的映射。
     *
     * @param key 当前操作所用的键或值
     * @param mappingFunction {@code Function} 类型的 {@code mappingFunction}
     * @return {@code V} 类型的返回结果
     */
    @Override
    public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
        if (key == null) {
            return null;
        }
        return super.computeIfAbsent(key, mappingFunction);
    }

    @Override
    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        if (key == null) {
            return null;
        }
        return super.computeIfPresent(key, remappingFunction);
    }

    @Override
    public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        if (key == null) {
            return null;
        }
        return super.compute(key, remappingFunction);
    }

    @Override
    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        // if value == null ,HashMap will throw NPE
        if (key == null && value != null) {
            return null;
        }
        return super.merge(key, value, remappingFunction);
    }
}