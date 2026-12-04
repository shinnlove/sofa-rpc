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
package com.alipay.sofa.rpc.codec.snappy;

/**
 * 表示输入的压缩数据无法按预期块格式解释。
 */
public class CorruptionException extends RuntimeException {
    public CorruptionException() {
    }

    /**
     * 用传入的错误说明构造异常，供上层识别失败阶段。
     *
     * @param message 文本值
     */
    public CorruptionException(String message) {
        super(message);
    }

    /**
     * 构造异常时保留底层失败原因，使上层可以回溯原调用。
     *
     * @param message 文本值
     * @param cause 导致操作失败的异常
     */
    public CorruptionException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * 构造异常时保留底层失败原因，使上层可以回溯原调用。
     *
     * @param cause 导致操作失败的异常
     */
    public CorruptionException(Throwable cause) {
        super(cause);
    }
}
