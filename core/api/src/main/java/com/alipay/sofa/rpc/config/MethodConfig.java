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
package com.alipay.sofa.rpc.config;

import com.alipay.sofa.rpc.core.invoke.SofaResponseCallback;

import java.io.Serializable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 为接口中的指定方法覆盖调用参数，例如超时或重试，使不同方法能采用不同策略。
 *
 * 方法级配置
 *
 * @author <a href=mailto:zhanggeng.zg@antfin.com>GengZhang</a>
 */
public class MethodConfig implements Serializable {

    private static final long      serialVersionUID = -8594337650648536897L;

    /*-------------配置项开始----------------*/
    /**
     * 方法名称，无法做到重载方法的配置
     */
    private String                 name;

    /**
     * The Parameters. 自定义参数
     */
    protected Map<String, String>  parameters;

    /**
     * The Timeout. 远程调用超时时间(毫秒)
     */
    protected Integer              timeout;

    /**
     * The Retries. 失败后重试次数
     */
    protected Integer              retries;

    /**
     * 调用方式
     */
    protected String               invokeType;

    /**
     * The Validation. 是否jsr303验证
     */
    protected Boolean              validation;

    /**
     * 返回值之前的listener
     */
    protected SofaResponseCallback onReturn;

    /**
     * 最大并发执行（不管服务端还是客户端）
     */
    protected Integer              concurrents;

    /**
     * 是否启用客户端缓存
     */
    protected Boolean              cache;

    /**
     * 是否启动压缩
     */
    protected String               compress;

    /**
     * 目标参数（机房/分组）索引，第一个参数从0开始
     * // TODO 待实现
     */
    protected Integer              dstParam;

    /*-------------配置项结束----------------*/

    /**
     * 返回对外使用的名称。
     *
     * Gets name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * 设置对外使用的名称。
     *
     * Sets name.
     *
     * @param name the name
     * @return 当前对象，便于继续配置
     */
    public MethodConfig setName(String name) {
        this.name = name;
        return this;
    }

    /**
     * 返回附加配置参数的映射。
     *
     * Gets parameters.
     *
     * @return the parameters
     */
    public Map<String, String> getParameters() {
        return parameters;
    }

    /**
     * Sets parameters.
     *
     * @param parameters the parameters
     */
    public MethodConfig setParameters(Map<String, String> parameters) {
        if (this.parameters == null) {
            this.parameters = new ConcurrentHashMap<String, String>();
            this.parameters.putAll(parameters);
        }
        return this;
    }

    /**
     * 返回此操作的超时设置。
     *
     * Gets timeout.
     *
     * @return the timeout
     */
    public Integer getTimeout() {
        return timeout == null ? 0 : timeout;
    }

    /**
     * 设置此操作的超时设置。
     *
     * Sets timeout.
     *
     * @param timeout the timeout
     * @return 当前对象，便于继续配置
     */
    public MethodConfig setTimeout(Integer timeout) {
        this.timeout = timeout;
        return this;
    }

    /**
     * 返回首次调用失败后允许再尝试的次数。
     *
     * Gets retries.
     *
     * @return the retries
     */
    public Integer getRetries() {
        return retries;
    }

    /**
     * 设置首次调用失败后允许再尝试的次数。
     *
     * Sets retries.
     *
     * @param retries the retries
     * @return 当前对象，便于继续配置
     */
    public MethodConfig setRetries(Integer retries) {
        this.retries = retries;
        return this;
    }

    /**
     * 返回同步、异步或单向等调用方式。
     *
     * Gets invoke type.
     *
     * @return the invoke type
     */
    public String getInvokeType() {
        return invokeType;
    }

    /**
     * 设置同步、异步或单向等调用方式。
     *
     * Sets invoke type.
     *
     * @param invokeType the invoke type
     * @return the invoke type
     */
    public MethodConfig setInvokeType(String invokeType) {
        this.invokeType = invokeType;
        return this;
    }

    /**
     * 返回最大并发执行（不管服务端还是客户端）。
     *
     * Gets concurrents.
     *
     * @return the concurrents
     */
    public Integer getConcurrents() {
        return concurrents;
    }

    /**
     * 设置最大并发执行（不管服务端还是客户端）。
     *
     * Sets concurrents.
     *
     * @param concurrents the concurrents
     * @return 当前对象，便于继续配置
     */
    public MethodConfig setConcurrents(Integer concurrents) {
        this.concurrents = concurrents;
        return this;
    }

    /**
     * 返回是否启用客户端缓存。
     *
     * Gets cache.
     *
     * @return the cache
     */
    public Boolean getCache() {
        return cache;
    }

    /**
     * 设置是否启用客户端缓存。
     *
     * Sets cache.
     *
     * @param cache the cache
     * @return 当前对象，便于继续配置
     */
    public MethodConfig setCache(Boolean cache) {
        this.cache = cache;
        return this;
    }

    /**
     * 设置The Validation. 是否jsr303验证。
     *
     * Sets validation.
     *
     * @param validation the validation
     * @return 当前对象，便于继续配置
     */
    public MethodConfig setValidation(Boolean validation) {
        this.validation = validation;
        return this;
    }

    /**
     * 返回The Validation. 是否jsr303验证。
     *
     * Gets validation.
     *
     * @return the validation
     */
    public Boolean getValidation() {
        return validation;
    }

    /**
     * 返回返回值之前的listener。
     *
     * Gets onReturn.
     *
     * @return the onReturn
     */
    public SofaResponseCallback getOnReturn() {
        return onReturn;
    }

    /**
     * 设置返回值之前的listener。
     *
     * Sets onReturn.
     *
     * @param onReturn the onReturn
     * @return 当前对象，便于继续配置
     */
    public MethodConfig setOnReturn(SofaResponseCallback onReturn) {
        this.onReturn = onReturn;
        return this;
    }

    /**
     * 返回是否启动压缩。
     *
     * Gets compress.
     *
     * @return the compress
     */
    public String getCompress() {
        return compress;
    }

    /**
     * 设置是否启动压缩。
     *
     * Sets compress.
     *
     * @param compress the compress
     * @return 当前对象，便于继续配置
     */
    public MethodConfig setCompress(String compress) {
        this.compress = compress;
        return this;
    }

    /**
     * 返回目标参数（机房/分组）索引，第一个参数从0开始。
     *
     * Gets dst param.
     *
     * @return the dst param
     */
    public Integer getDstParam() {
        return dstParam;
    }

    /**
     * 设置目标参数（机房/分组）索引，第一个参数从0开始。
     *
     * Sets dst param.
     *
     * @param dstParam the dst param
     * @return 当前对象，便于继续配置
     */
    public MethodConfig setDstParam(Integer dstParam) {
        this.dstParam = dstParam;
        return this;
    }

    /**
     * 通过{@code parameters.put} 写入键值映射。
     *
     * Sets parameter.
     *
     * @param key   the key
     * @param value the value
     * @return 当前对象，便于继续配置
     */
    public MethodConfig setParameter(String key, String value) {
        if (parameters == null) {
            parameters = new ConcurrentHashMap<String, String>();
        }
        parameters.put(key, value);
        return this;
    }

    /**
     * Gets parameter.
     *
     * @param key the key
     * @return the value
     */
    public String getParameter(String key) {
        return parameters == null ? null : parameters.get(key);
    }
}
