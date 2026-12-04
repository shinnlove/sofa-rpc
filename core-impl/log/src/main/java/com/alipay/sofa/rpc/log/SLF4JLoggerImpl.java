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
package com.alipay.sofa.rpc.log;

import com.alipay.sofa.rpc.common.utils.StringUtils;

/**
 * 封装框架日志的编码、取得或输出，供业务路径记录带应用信息的诊断事件。 具体处理见{@link #prefix}。
 *
 * Logger base on native slf4j
 *
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 */
public class SLF4JLoggerImpl implements Logger {
    private final org.slf4j.Logger logger;

    /**
     * 用对外使用的名称初始化当前实例。
     *
     * @param name 对外使用的名称
     */
    public SLF4JLoggerImpl(String name) {
        logger = org.slf4j.LoggerFactory.getLogger(name);
    }

    /**
     * 用消息类型或其表示初始化当前实例。
     *
     * @param clazz 消息类型或其表示
     */
    public SLF4JLoggerImpl(Class clazz) {
        logger = org.slf4j.LoggerFactory.getLogger(clazz);
    }

    /**
     * 按指定名称或类型取得组件使用的日志记录器。
     *
     * @return {@code org.slf4j.Logger} 类型的返回结果
     */
    protected org.slf4j.Logger getLogger() {
        return logger;
    }

    /**
     * 按指定名称或类型取得组件使用的日志记录器。
     *
     * @param appName 应用名称
     * @return {@code org.slf4j.Logger} 类型的返回结果
     */
    protected org.slf4j.Logger getLogger(String appName) {
        return logger;
    }

    /**
     * 返回对外使用的名称。
     *
     * @return 文本值
     * @see com.alipay.sofa.rpc.log.Logger#getName
     */
    @Override
    public String getName() {
        return getLogger().getName();
    }

    /**
     * 检查是否启用 DEBUG 级别的输出。
     *
     * @return 判断成立时返回 true
     * @see com.alipay.sofa.rpc.log.Logger#isDebugEnabled()
     */
    @Override
    public boolean isDebugEnabled() {
        return getLogger().isDebugEnabled();
    }

    /**
     * 记录 DEBUG 级别的日志。
     *
     * @param message 文本值
     * @see com.alipay.sofa.rpc.log.Logger#debug(String)
     */
    @Override
    public void debug(String message) {
        getLogger().debug(message);
    }

    /**
     * 记录 DEBUG 级别的日志。
     *
     * @param format 文本值
     * @param args 按声明顺序传入的参数
     * @see com.alipay.sofa.rpc.log.Logger#debug(String, Object[])
     */
    @Override
    public void debug(String format, Object... args) {
        getLogger().debug(format, args);
    }

    /**
     * 记录 DEBUG 级别的日志。
     *
     * @param message 文本值
     * @param t 调用或处理阶段的异常
     * @see com.alipay.sofa.rpc.log.Logger#debug(String, Throwable)
     */
    @Override
    public void debug(String message, Throwable t) {
        getLogger().debug(message, t);
    }

    /**
     * 检查是否启用 DEBUG 级别的输出。
     *
     * @param appName 应用名称
     * @return 判断成立时返回 true
     * @see com.alipay.sofa.rpc.log.Logger#isDebugEnabled(String)
     */
    @Override
    public boolean isDebugEnabled(String appName) {
        return getLogger(appName).isDebugEnabled();
    }

    /**
     * 将处理交给{@link #prefix}。
     *
     * @param appName 应用名称
     * @param message 文本值
     * @see com.alipay.sofa.rpc.log.Logger#debugWithApp(String, String)
     */
    @Override
    public void debugWithApp(String appName, String message) {
        getLogger(appName).debug(prefix(appName) + message);
    }

    /**
     * 将处理交给{@link #prefix}。
     *
     * @param appName 应用名称
     * @param format 文本值
     * @param args 按声明顺序传入的参数
     * @see com.alipay.sofa.rpc.log.Logger#debugWithApp(String, String, Object[])
     */
    @Override
    public void debugWithApp(String appName, String format, Object... args) {
        getLogger(appName).debug(prefix(appName) + format, args);
    }

    /**
     * 将处理交给{@link #prefix}。
     *
     * @param appName 应用名称
     * @param message 文本值
     * @param t 调用或处理阶段的异常
     * @see com.alipay.sofa.rpc.log.Logger#debugWithApp(String, String, Throwable)
     */
    @Override
    public void debugWithApp(String appName, String message, Throwable t) {
        getLogger(appName).debug(prefix(appName) + message, t);
    }

    /**
     * 检查是否启用 INFO 级别的输出。
     *
     * @return 判断成立时返回 true
     * @see com.alipay.sofa.rpc.log.Logger#isInfoEnabled()
     */
    @Override
    public boolean isInfoEnabled() {
        return getLogger().isInfoEnabled();
    }

    /**
     * 记录 INFO 级别的日志。
     *
     * @param message 文本值
     * @see com.alipay.sofa.rpc.log.Logger#info(String)
     */
    @Override
    public void info(String message) {
        getLogger().info(message);
    }

    /**
     * 记录 INFO 级别的日志。
     *
     * @param format 文本值
     * @param args 按声明顺序传入的参数
     * @see com.alipay.sofa.rpc.log.Logger#info(String, Object[])
     */
    @Override
    public void info(String format, Object... args) {
        getLogger().info(format, args);
    }

    /**
     * 记录 INFO 级别的日志。
     *
     * @param message 文本值
     * @param t 调用或处理阶段的异常
     * @see com.alipay.sofa.rpc.log.Logger#info(String, Throwable)
     */
    @Override
    public void info(String message, Throwable t) {
        getLogger().info(message, t);
    }

    /**
     * 检查是否启用 INFO 级别的输出。
     *
     * @param appName 应用名称
     * @return 判断成立时返回 true
     * @see com.alipay.sofa.rpc.log.Logger#isInfoEnabled(String)
     */
    @Override
    public boolean isInfoEnabled(String appName) {
        return getLogger(appName).isInfoEnabled();
    }

    /**
     * 将处理交给{@link #prefix}。
     *
     * @param appName 应用名称
     * @param message 文本值
     * @see com.alipay.sofa.rpc.log.Logger#infoWithApp(String, String)
     */
    @Override
    public void infoWithApp(String appName, String message) {
        getLogger(appName).info(prefix(appName) + message);
    }

    /**
     * 将处理交给{@link #prefix}。
     *
     * @param appName 应用名称
     * @param format 文本值
     * @param args 按声明顺序传入的参数
     * @see com.alipay.sofa.rpc.log.Logger#infoWithApp(String, String, Object[])
     */
    @Override
    public void infoWithApp(String appName, String format, Object... args) {
        getLogger(appName).info(prefix(appName) + format, args);
    }

    /**
     * 将处理交给{@link #prefix}。
     *
     * @param appName 应用名称
     * @param message 文本值
     * @param t 调用或处理阶段的异常
     * @see com.alipay.sofa.rpc.log.Logger#infoWithApp(String, String, Throwable)
     */
    @Override
    public void infoWithApp(String appName, String message, Throwable t) {
        getLogger(appName).info(prefix(appName) + message, t);
    }

    /**
     * 检查是否启用 WARN 级别的输出。
     *
     * @return 判断成立时返回 true
     * @see com.alipay.sofa.rpc.log.Logger#isWarnEnabled()
     */
    @Override
    public boolean isWarnEnabled() {
        return getLogger().isWarnEnabled();
    }

    /**
     * 记录 WARN 级别的日志。
     *
     * @param message 文本值
     * @see com.alipay.sofa.rpc.log.Logger#warn(String)
     */
    @Override
    public void warn(String message) {
        getLogger().warn(message);
    }

    /**
     * 记录 WARN 级别的日志。
     *
     * @param format 文本值
     * @param args 按声明顺序传入的参数
     * @see com.alipay.sofa.rpc.log.Logger#warn(String, Object[])
     */
    @Override
    public void warn(String format, Object... args) {
        getLogger().warn(format, args);
    }

    /**
     * 记录 WARN 级别的日志。
     *
     * @param message 文本值
     * @param t 调用或处理阶段的异常
     * @see com.alipay.sofa.rpc.log.Logger#warn(String, Throwable)
     */
    @Override
    public void warn(String message, Throwable t) {
        getLogger().warn(message, t);
    }

    /**
     * 检查是否启用 WARN 级别的输出。
     *
     * @param appName 应用名称
     * @return 判断成立时返回 true
     * @see com.alipay.sofa.rpc.log.Logger#isWarnEnabled(String)
     */
    @Override
    public boolean isWarnEnabled(String appName) {
        return getLogger(appName).isWarnEnabled();
    }

    /**
     * 将处理交给{@link #prefix}。
     *
     * @param appName 应用名称
     * @param message 文本值
     * @see com.alipay.sofa.rpc.log.Logger#warnWithApp(String, String)
     */
    @Override
    public void warnWithApp(String appName, String message) {
        getLogger(appName).warn((prefix(appName)) + message);
    }

    /**
     * 将处理交给{@link #prefix}。
     *
     * @param appName 应用名称
     * @param format 文本值
     * @param args 按声明顺序传入的参数
     * @see com.alipay.sofa.rpc.log.Logger#warnWithApp(String, String, Object[])
     */
    @Override
    public void warnWithApp(String appName, String format, Object... args) {
        getLogger(appName).warn(prefix(appName) + format, args);
    }

    /**
     * 将处理交给{@link #prefix}。
     *
     * @param appName 应用名称
     * @param message 文本值
     * @param t 调用或处理阶段的异常
     * @see com.alipay.sofa.rpc.log.Logger#warnWithApp(String, String, Throwable)
     */
    @Override
    public void warnWithApp(String appName, String message, Throwable t) {
        getLogger(appName).warn(prefix(appName) + message, t);
    }

    /**
     * 检查是否启用 ERROR 级别的输出。
     *
     * @return 判断成立时返回 true
     * @see com.alipay.sofa.rpc.log.Logger#isErrorEnabled()
     */
    @Override
    public boolean isErrorEnabled() {
        return getLogger().isErrorEnabled();
    }

    /**
     * 记录 ERROR 级别的日志。
     *
     * @param message 文本值
     * @see com.alipay.sofa.rpc.log.Logger#error(String)
     */
    @Override
    public void error(String message) {
        getLogger().error(message);
    }

    /**
     * 记录 ERROR 级别的日志。
     *
     * @param format 文本值
     * @param args 按声明顺序传入的参数
     * @see com.alipay.sofa.rpc.log.Logger#error(String, Object[])
     */
    @Override
    public void error(String format, Object... args) {
        getLogger().error(format, args);
    }

    /**
     * 记录 ERROR 级别的日志。
     *
     * @param message 文本值
     * @param t 调用或处理阶段的异常
     * @see com.alipay.sofa.rpc.log.Logger#error(String, Throwable)
     */
    @Override
    public void error(String message, Throwable t) {
        getLogger().error(message, t);
    }

    /**
     * 检查是否启用 ERROR 级别的输出。
     *
     * @param appName 应用名称
     * @return 判断成立时返回 true
     * @see com.alipay.sofa.rpc.log.Logger#isErrorEnabled(String)
     */
    @Override
    public boolean isErrorEnabled(String appName) {
        return getLogger(appName).isErrorEnabled();
    }

    /**
     * 将处理交给{@link #prefix}。
     *
     * @param appName 应用名称
     * @param message 文本值
     * @see com.alipay.sofa.rpc.log.Logger#errorWithApp(String, String)
     */
    @Override
    public void errorWithApp(String appName, String message) {
        getLogger(appName).error(prefix(appName) + message);
    }

    /**
     * 将处理交给{@link #prefix}。
     *
     * @param appName 应用名称
     * @param format 文本值
     * @param args 按声明顺序传入的参数
     * @see com.alipay.sofa.rpc.log.Logger#errorWithApp(String, String, Object[])
     */
    @Override
    public void errorWithApp(String appName, String format, Object... args) {
        getLogger(appName).error(prefix(appName) + format, args);
    }

    /**
     * 将处理交给{@link #prefix}。
     *
     * @param appName 应用名称
     * @param message 文本值
     * @param t 调用或处理阶段的异常
     * @see com.alipay.sofa.rpc.log.Logger#errorWithApp(String, String, Throwable)
     */
    @Override
    public void errorWithApp(String appName, String message, Throwable t) {
        getLogger(appName).error(prefix(appName) + message, t);
    }

    private String prefix(String appName) {
        return appName == null ? StringUtils.EMPTY : "[" + appName + "]";
    }
}