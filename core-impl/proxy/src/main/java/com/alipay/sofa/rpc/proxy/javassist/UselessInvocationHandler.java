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
package com.alipay.sofa.rpc.proxy.javassist;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

/**
 * 处理代理初始化期间尚无有效业务调用器的情形。
 *
 * Just for adapter of jdk
 *
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 */
public class UselessInvocationHandler implements InvocationHandler {
    /**
     * 此实现未提供该操作，调用时抛出 UnsupportedOperationException。
     *
     * @param proxy {@code Object} 类型的 {@code proxy}
     * @param method 本地解析的反射方法
     * @param args 按声明顺序传入的参数
     * @return {@code Object} 类型的返回结果
     * @throws Throwable 执行该操作时向调用方传播的异常
     */
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        throw new UnsupportedOperationException("This class just for adapted to java proxy");
    }
}
