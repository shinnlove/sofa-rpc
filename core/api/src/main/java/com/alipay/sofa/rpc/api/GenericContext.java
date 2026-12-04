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
package com.alipay.sofa.rpc.api;

/**
 * 为只知道服务名、方法名和参数描述的调用提供泛化请求入口或上下文。
 *
 * GenericContext
 * 
 * @author <a href="mailto:caojie.cj@antfin.com">CaoJie</a>
 */
public class GenericContext {

    public static final GenericContext EMPTY_GENERIC_CONTEXT = new GenericContext() {
                                                                 @Override
                                                                 public void setClientTimeout(long clientTimeout) {
                                                                     throw new UnsupportedOperationException();
                                                                 }

                                                                 @Override
                                                                 public long getClientTimeout() {
                                                                     return 0;
                                                                 }
                                                             };

    /**
     * 超时时间
     */
    private long                       clientTimeout;

    /**
     * 返回连接或调用的超时设置，单位为毫秒。
     *
     * @return 长整型值
     */
    public long getClientTimeout() {
        return clientTimeout;
    }

    /**
     * 设置连接或调用的超时设置，单位为毫秒。
     *
     * @param clientTimeout 连接或调用的超时设置，单位为毫秒
     */
    public void setClientTimeout(long clientTimeout) {
        this.clientTimeout = clientTimeout;
    }
}
