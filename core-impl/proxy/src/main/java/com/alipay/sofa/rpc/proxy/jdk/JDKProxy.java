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
package com.alipay.sofa.rpc.proxy.jdk;

import com.alipay.sofa.rpc.common.utils.ClassLoaderUtils;
import com.alipay.sofa.rpc.ext.Extension;
import com.alipay.sofa.rpc.invoke.Invoker;
import com.alipay.sofa.rpc.proxy.Proxy;

import java.lang.reflect.InvocationHandler;

/**
 * 通过 JDK 动态代理创建服务接口实例，将方法调用转入 JDKInvocationHandler。
 *
 * Proxy implement base on jdk
 *
 * @author <a href=mailto:zhanggeng.zg@antfin.com>GengZhang</a>
 */
@Extension("jdk")
public class JDKProxy implements Proxy {

    /**
     * 为目标接口建立 JDK 动态代理，由调用处理器接受其方法调用。
     *
     * @param <T> 类型参数
     * @param interfaceClass 对外暴露的接口类型
     * @param proxyInvoker 承接后续调用的执行入口
     * @return 接口或声明类型对应的结果
     * @see com.alipay.sofa.rpc.proxy.Proxy#getProxy
     */
    @Override
    public <T> T getProxy(Class<T> interfaceClass, Invoker proxyInvoker) {
        InvocationHandler handler = new JDKInvocationHandler(interfaceClass, proxyInvoker);
        ClassLoader classLoader = ClassLoaderUtils.getCurrentClassLoader();
        T result = (T) java.lang.reflect.Proxy.newProxyInstance(classLoader,
            new Class[] { interfaceClass }, handler);
        return result;
    }

    /**
     * 从当前实现或代理中取得相应的调用器。
     *
     * @param proxyObject {@code Object} 类型的 {@code proxyObject}
     * @return 承接调用的执行入口
     * @see com.alipay.sofa.rpc.proxy.Proxy#getInvoker
     */
    @Override
    public Invoker getInvoker(Object proxyObject) {
        return parseInvoker(proxyObject);
    }

    /**
     * 从代理暴露的结构中还原其绑定的调用器。
     *
     * Parse proxy invoker from proxy object
     *
     * @param proxyObject Proxy object
     * @return proxy invoker
     */
    public static Invoker parseInvoker(Object proxyObject) {
        InvocationHandler handler = java.lang.reflect.Proxy.getInvocationHandler(proxyObject);
        if (handler instanceof JDKInvocationHandler) {
            return ((JDKInvocationHandler) handler).getProxyInvoker();
        }
        return null;
    }
}
