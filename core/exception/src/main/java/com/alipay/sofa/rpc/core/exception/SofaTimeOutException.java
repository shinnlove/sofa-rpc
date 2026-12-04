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
package com.alipay.sofa.rpc.core.exception;

/**
 * 为调用路径提供可分类的错误表示，调用方据类型或错误码决定传播和重试。
 *
 * SOFA RPC Timeout Exception
 *
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 */
public class SofaTimeOutException extends SofaRpcException {

    private static final long serialVersionUID = 1L;

    /**
     * 用传入的错误说明构造异常，供上层识别失败阶段。
     *
     * @param desc 文本值
     */
    public SofaTimeOutException(String desc) {
        super(RpcErrorType.CLIENT_TIMEOUT, desc);
    }

    /**
     * 构造异常时保留底层失败原因，使上层可以回溯原调用。
     *
     * @param t 调用或处理阶段的异常
     */
    public SofaTimeOutException(Throwable t) {
        super(RpcErrorType.CLIENT_TIMEOUT, t);
    }

    /**
     * 构造异常时保留底层失败原因，使上层可以回溯原调用。
     *
     * @param desc 文本值
     * @param t 调用或处理阶段的异常
     */
    public SofaTimeOutException(String desc, Throwable t) {
        super(RpcErrorType.CLIENT_TIMEOUT, desc, t);
    }

}
