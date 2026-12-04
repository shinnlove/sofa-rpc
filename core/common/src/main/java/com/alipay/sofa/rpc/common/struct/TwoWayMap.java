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
package com.alipay.sofa.rpc.common.struct;

import javax.annotation.concurrent.ThreadSafe;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 封装框架内部使用的映射或集合操作，使共享数据按相应容器的约定访问。 具体处理见{@link #remove}、{@link #put}。
 *
 * two-way map, you can get key by value, or get value by key.
 *
 * @author <a href=mailto:zhanggeng.zg@antfin.com>GengZhang</a>
 */
@ThreadSafe
public class TwoWayMap<K, V> implements Map<K, V> {

    private ConcurrentMap<K, V> kvMap = new ConcurrentHashMap<K, V>();

    private ConcurrentMap<V, K> vkMap = new ConcurrentHashMap<V, K>();

    private ReentrantLock       lock  = new ReentrantLock();

    /**
     * 返回 {@code kvMap} 当前包含的元素数量。
     *
     * @return 整型值
     */
    @Override
    public int size() {
        return kvMap.size();
    }

    /**
     * 返回容器或文本是否为空的判断结果。
     *
     * @return 判断成立时返回 true
     */
    @Override
    public boolean isEmpty() {
        return kvMap.isEmpty();
    }

    /**
     * 检查 {@code kvMap} 中是否存在键 {@code key}。
     *
     * @param key 当前操作所用的键或值
     * @return 判断成立时返回 true
     */
    @Override
    public boolean containsKey(Object key) {
        return kvMap.containsKey(key);
    }

    /**
     * 检查 {@code vkMap} 中是否存在键 {@code value}。
     *
     * @param value 当前操作所用的键或值
     * @return 判断成立时返回 true
     */
    @Override
    public boolean containsValue(Object value) {
        return vkMap.containsKey(value);
    }

    /**
     * 按 {@code key} 从 {@code kvMap} 取得对应条目。
     *
     * @param key 当前操作所用的键或值
     * @return {@code V} 类型的返回结果
     */
    @Override
    public V get(Object key) {
        return kvMap.get(key);
    }

    /**
     * 返回当前操作所用的键或值。
     *
     * @param value 当前操作所用的键或值
     * @return {@code K} 类型的返回结果
     */
    public K getKey(Object value) {
        return vkMap.get(value);
    }

    /**
     * 通过{@code kvMap.put} 写入键值映射，通过{@code vkMap.put} 写入键值映射。
     *
     * @param key 当前操作所用的键或值
     * @param value 当前操作所用的键或值
     * @return {@code V} 类型的返回结果
     */
    @Override
    public V put(K key, V value) {
        lock.lock();
        try {
            kvMap.put(key, value);
            vkMap.put(value, key);
            return value;
        } finally {
            lock.unlock();
        }
    }

    /**
     * 通过{@code kvMap.remove} 移除相应条目，通过{@code vkMap.remove} 移除相应条目。
     *
     * @param key 当前操作所用的键或值
     * @return {@code V} 类型的返回结果
     */
    @Override
    public V remove(Object key) {
        lock.lock();
        try {
            V value = kvMap.remove(key);
            vkMap.remove(value);
            return value;
        } finally {
            lock.unlock();
        }
    }

    /**
     * 将处理交给{@link #put}。
     *
     * @param m 键值映射
     */
    @Override
    public void putAll(Map<? extends K, ? extends V> m) {
        for (Entry<? extends K, ? extends V> entry : m.entrySet()) {
            put(entry.getKey(), entry.getValue());
        }
    }

    /**
     * 通过{@code kvMap.clear} 清空已有内容，通过{@code vkMap.clear} 清空已有内容。
     */
    @Override
    public void clear() {
        lock.tryLock();
        try {
            kvMap.clear();
            vkMap.clear();
        } finally {
            lock.unlock();
        }
    }

    /**
     * 委托 {@code kvMap.keySet} 处理并返回其结果。
     *
     * @return {@code Set<K>} 类型的返回结果
     */
    @Override
    public Set<K> keySet() {
        return kvMap.keySet();
    }

    /**
     * 委托 {@code kvMap.values} 处理并返回其结果。
     *
     * @return {@code Collection<V>} 类型的返回结果
     */
    @Override
    public Collection<V> values() {
        return kvMap.values();
    }

    /**
     * 委托 {@code kvMap.entrySet} 处理并返回其结果。
     *
     * @return {@code Set<Entry<K, V>>} 类型的返回结果
     */
    @Override
    public Set<Entry<K, V>> entrySet() {
        return kvMap.entrySet();
    }
}
