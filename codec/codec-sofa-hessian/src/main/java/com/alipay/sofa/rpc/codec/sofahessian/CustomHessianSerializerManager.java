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

import com.alipay.sofa.rpc.codec.sofahessian.serialize.CustomHessianSerializer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 组织 Hessian 的定制类型处理，使指定消息可以使用专门的序列化或反序列化实现。 具体处理见{@link #addSerializer}。
 * @author <a href=mailto:leizhiyuan@gmail.com>leizhiyuan</a>
 */
public class CustomHessianSerializerManager {

    private final static Map<Class, CustomHessianSerializer> CUSTOM_SERIALIZERS = new ConcurrentHashMap<Class, CustomHessianSerializer>(
                                                                                    2);

    /**
     * 返回对象与传输字节之间的序列化器或其标识。
     *
     * @param clazz 消息类型或其表示
     * @return {@code CustomHessianSerializer} 类型的返回结果
     */
    public static CustomHessianSerializer getSerializer(Class clazz) {
        return CUSTOM_SERIALIZERS.get(clazz);
    }

    /**
     * 按消息类型登记定制的 Hessian 处理器，供编解码阶段查找。
     *
     * @param clazz 消息类型或其表示
     * @param serializerManager {@code CustomHessianSerializer} 类型的 {@code serializerManager}
     */
    public static void addSerializer(Class clazz, CustomHessianSerializer serializerManager) {
        CUSTOM_SERIALIZERS.put(clazz, serializerManager);
    }
}
