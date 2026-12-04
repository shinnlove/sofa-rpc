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
package com.alipay.sofa.rpc.proxy.bytebuddy;

import com.alipay.sofa.rpc.core.request.SofaRequest;
import com.alipay.sofa.rpc.core.response.SofaResponse;
import com.alipay.sofa.rpc.invoke.Invoker;
import com.alipay.sofa.rpc.message.MessageBuilder;
import net.bytebuddy.implementation.bind.annotation.AllArguments;
import net.bytebuddy.implementation.bind.annotation.Origin;
import net.bytebuddy.implementation.bind.annotation.RuntimeType;
import net.bytebuddy.implementation.bind.annotation.This;

import java.lang.reflect.Method;

/**
 * 接收 Byte Buddy 截获的业务方法并衔接框架的 Invoker。
 * @author bystander
 * @version $Id: BytebuddyInvocationHandler.java, v 0.1 2019年01月30日 12:31 bystander Exp $
 */
public class BytebuddyInvocationHandler {

    /** 承接后续调用的执行入口。 */
    private Invoker proxyInvoker;

    /**
     * 构造时保存承接后续调用的执行入口。
     *
     * @param proxyInvoker 承接后续调用的执行入口
     */
    public BytebuddyInvocationHandler(Invoker proxyInvoker) {

        this.proxyInvoker = proxyInvoker;
    }

    /**
     * 返回承接后续调用的执行入口。
     *
     * @return 承接调用的执行入口
     */
    public Invoker getProxyInvoker() {
        return proxyInvoker;
    }

    /**
     * 设置承接后续调用的执行入口。
     *
     * @param proxyInvoker 承接后续调用的执行入口
     */
    public void setProxyInvoker(Invoker proxyInvoker) {
        this.proxyInvoker = proxyInvoker;
    }

    /**
     * 通过{@code proxyInvoker.invoke} 转交后续调用。
     *
     * @param proxy {@code Object} 类型的 {@code proxy}
     * @param method 本地解析的反射方法
     * @param args 按声明顺序传入的参数
     * @return {@code Object} 类型的返回结果
     * @throws Throwable 执行该操作时向调用方传播的异常
     */
    @RuntimeType
    public Object byteBuddyInvoke(@This Object proxy, @Origin Method method, @AllArguments @RuntimeType Object[] args)
        throws Throwable {
        String name = method.getName();
        if ("equals".equals(name)) {
            Object another = args[0];
            return proxy == another ||
                (proxy.getClass().isInstance(another) && proxyInvoker.equals(BytebuddyProxy.parseInvoker(another)));
        } else if ("hashCode".equals(name)) {
            return proxyInvoker.hashCode();
        } else if ("toString".equals(name)) {
            return proxyInvoker.toString();
        }

        SofaRequest request = MessageBuilder.buildSofaRequest(method.getDeclaringClass(), method,
            method.getParameterTypes(), args);
        SofaResponse response = proxyInvoker.invoke(request);

        return response.getAppResponse();
    }
}