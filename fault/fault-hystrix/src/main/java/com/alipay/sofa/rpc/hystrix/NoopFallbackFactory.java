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

/**
 * 提供空操作的后备工厂实现，作为无自定义备用逻辑时的选项。
 *
 * Default implements, always returns null
 *
 * @author <a href=mailto:scienjus@gmail.com>ScienJus</a>
 */
public class NoopFallbackFactory<T> implements FallbackFactory<T> {

    /**
     * 此实现固定返回 {@code null}，由调用方决定后续处理。
     *
     * @param context {@code FallbackContext} 类型的 {@code context}
     * @return 接口或声明类型对应的结果
     * @see com.alipay.sofa.rpc.hystrix.FallbackFactory#create
     */
    @Override
    public T create(FallbackContext context) {
        return null;
    }
}