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

import com.alipay.sofa.rpc.core.response.SofaResponse;

/**
 * 连接 Hystrix 的命令配置、失败现场或异步结果与 SOFARPC 调用链。 具体处理见{@link #invoke}。
 *
 * Basic interface for {@link SofaHystrixCommand} and {@link SofaAsyncHystrixCommand}
 *
 * @author <a href=mailto:scienjus@gmail.com>ScienJus</a>
 */
public interface SofaHystrixInvokable {

    SofaResponse invoke();
}
