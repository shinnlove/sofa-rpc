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

/**
 * 封装框架日志的编码、取得或输出，供业务路径记录带应用信息的诊断事件。
 *
 * Just Logger.
 *
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 */
public interface Logger {

    /**
     * 返回对外使用的名称。
     *
     * Gets name.
     *
     * @return the name
     */
    String getName();

    /**
     * 检查是否启用 DEBUG 级别的输出。
     *
     * Is debug enabled boolean.
     *
     * @return the boolean
     */
    boolean isDebugEnabled();

    /**
     * 记录 DEBUG 级别的日志。
     *
     * Debug.
     *
     * @param message the message
     */
    void debug(String message);

    /**
     * 记录 DEBUG 级别的日志。
     *
     * Debug.
     *
     * @param format the format
     * @param args   the args
     */
    void debug(String format, Object... args);

    /**
     * 记录 DEBUG 级别的日志。
     *
     * Debug.
     *
     * @param message the message
     * @param t       the t
     */
    void debug(String message, Throwable t);

    /**
     * 检查是否启用 DEBUG 级别的输出。
     *
     * Is debug enabled boolean.
     *
     * @param appName the app name
     * @return the boolean
     */
    boolean isDebugEnabled(String appName);

    /**
     * 带上应用名记录 DEBUG 级别的日志。
     *
     * Debug with app.
     *
     * @param appName the app name
     * @param message the message
     */
    void debugWithApp(String appName, String message);

    /**
     * 带上应用名记录 DEBUG 级别的日志。
     *
     * Debug with app.
     *
     * @param appName the app name
     * @param format  the format
     * @param args    the args
     */
    void debugWithApp(String appName, String format, Object... args);

    /**
     * 带上应用名记录 DEBUG 级别的日志。
     *
     * Debug with app.
     *
     * @param appName the app name
     * @param message the message
     * @param t       the t
     */
    void debugWithApp(String appName, String message, Throwable t);

    /**
     * 检查是否启用 INFO 级别的输出。
     *
     * Is info enabled boolean.
     *
     * @return the boolean
     */
    boolean isInfoEnabled();

    /**
     * 记录 INFO 级别的日志。
     *
     * Info.
     *
     * @param message the message
     */
    void info(String message);

    /**
     * 记录 INFO 级别的日志。
     *
     * Info.
     *
     * @param format the format
     * @param args   the args
     */
    void info(String format, Object... args);

    /**
     * 记录 INFO 级别的日志。
     *
     * Info.
     *
     * @param message the message
     * @param t       the t
     */
    void info(String message, Throwable t);

    /**
     * 检查是否启用 INFO 级别的输出。
     *
     * Is info enabled boolean.
     *
     * @param appName the app name
     * @return the boolean
     */
    boolean isInfoEnabled(String appName);

    /**
     * 带上应用名记录 INFO 级别的日志。
     *
     * Info with app.
     *
     * @param appName the app name
     * @param message the message
     */
    void infoWithApp(String appName, String message);

    /**
     * 带上应用名记录 INFO 级别的日志。
     *
     * Info with app.
     *
     * @param appName the app name
     * @param format  the format
     * @param args    the args
     */
    void infoWithApp(String appName, String format, Object... args);

    /**
     * 带上应用名记录 INFO 级别的日志。
     *
     * Info with app.
     *
     * @param appName the app name
     * @param message the message
     * @param t       the t
     */
    void infoWithApp(String appName, String message, Throwable t);

    /**
     * 检查是否启用 WARN 级别的输出。
     *
     * Is warn enabled boolean.
     *
     * @return the boolean
     */
    boolean isWarnEnabled();

    /**
     * 记录 WARN 级别的日志。
     *
     * Warn.
     *
     * @param message the message
     */
    void warn(String message);

    /**
     * 记录 WARN 级别的日志。
     *
     * Warn.
     *
     * @param format the format
     * @param args   the args
     */
    void warn(String format, Object... args);

    /**
     * 记录 WARN 级别的日志。
     *
     * Warn.
     *
     * @param message the message
     * @param t       the t
     */
    void warn(String message, Throwable t);

    /**
     * 检查是否启用 WARN 级别的输出。
     *
     * Is warn enabled boolean.
     *
     * @param appName the app name
     * @return the boolean
     */
    boolean isWarnEnabled(String appName);

    /**
     * 带上应用名记录 WARN 级别的日志。
     *
     * Warn with app.
     *
     * @param appName the app name
     * @param message the message
     */
    void warnWithApp(String appName, String message);

    /**
     * 带上应用名记录 WARN 级别的日志。
     *
     * Warn with app.
     *
     * @param appName the app name
     * @param format  the format
     * @param args    the args
     */
    void warnWithApp(String appName, String format, Object... args);

    /**
     * 带上应用名记录 WARN 级别的日志。
     *
     * Warn with app.
     *
     * @param appName the app name
     * @param message the message
     * @param t       the t
     */
    void warnWithApp(String appName, String message, Throwable t);

    /**
     * 检查是否启用 ERROR 级别的输出。
     *
     * Is error enabled boolean.
     *
     * @return the boolean
     */
    boolean isErrorEnabled();

    /**
     * 记录 ERROR 级别的日志。
     *
     * Error.
     *
     * @param message the message
     */
    void error(String message);

    /**
     * 记录 ERROR 级别的日志。
     *
     * Error.
     *
     * @param format the format
     * @param args   the args
     */
    void error(String format, Object... args);

    /**
     * 记录 ERROR 级别的日志。
     *
     * Error.
     *
     * @param message the message
     * @param t       the t
     */
    void error(String message, Throwable t);

    /**
     * 检查是否启用 ERROR 级别的输出。
     *
     * Is error enabled boolean.
     *
     * @param appName the app name
     * @return the boolean
     */
    boolean isErrorEnabled(String appName);

    /**
     * 带上应用名记录 ERROR 级别的日志。
     *
     * Error with app.
     *
     * @param appName the app name
     * @param message the message
     */
    void errorWithApp(String appName, String message);

    /**
     * 带上应用名记录 ERROR 级别的日志。
     *
     * Error with app.
     *
     * @param appName the app name
     * @param format  the format
     * @param args    the args
     */
    void errorWithApp(String appName, String format, Object... args);

    /**
     * 带上应用名记录 ERROR 级别的日志。
     *
     * Error with app.
     *
     * @param appName the app name
     * @param message the message
     * @param t       the t
     */
    void errorWithApp(String appName, String message, Throwable t);

}
