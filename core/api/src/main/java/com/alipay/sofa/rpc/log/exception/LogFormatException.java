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
package com.alipay.sofa.rpc.log.exception;

/**
 * 表示框架查找日志码或格式化消息失败。
 *
 * 当日志格式化的时候抛出的异常
 *
 * @author <a href=mailto:hongwei.yhw@antfin.com>hongwei.yhw</a>
 */
public class LogFormatException extends RuntimeException {

    /**
     * 用传入的错误说明构造异常，供上层识别失败阶段。
     *
     * @param code 文本值
     */
    public LogFormatException(String code) {
        super("LogCode: " + code);
    }

    /**
     * 构造异常时保留底层失败原因，使上层可以回溯原调用。
     *
     * @param code 文本值
     * @param t 调用或处理阶段的异常
     */
    public LogFormatException(String code, Throwable t) {
        super("LogCode: " + code, t);
    }

}
