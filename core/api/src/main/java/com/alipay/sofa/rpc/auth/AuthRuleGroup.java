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
package com.alipay.sofa.rpc.auth;

import java.util.List;

/**
 * 表示服务授权规则中的结构化配置，规则、分组和条件在模型层组合。 具体处理见{@link #enable}。
 *
 * @author lepdou
 * @version $Id: AuthRuleGroup.java, v 0.1 2019年04月11日 下午7:53 lepdou Exp $
 */
public class AuthRuleGroup {

    /** 配置或订阅使用的数据标识。 */
    private String         dataId;

    /** 对象或消息的类型标识。 */
    private String         type;

    /** 相应功能是否启用。 */
    private int            enabled;

    /** 当前服务匹配的规则配置。 */
    private List<AuthRule> rules;

    /**
     * 判断 {@code enabled > 0} 是否成立。
     *
     * @return 判断成立时返回 true
     */
    public boolean enable() {
        return enabled > 0;
    }

    /**
     * 返回配置或订阅使用的数据标识。
     *
     * @return 文本值
     */
    public String getDataId() {
        return dataId;
    }

    /**
     * 设置配置或订阅使用的数据标识。
     *
     * @param dataId 配置或订阅使用的数据标识
     */
    public void setDataId(String dataId) {
        this.dataId = dataId;
    }

    /**
     * 返回对象或消息的类型标识。
     *
     * @return 文本值
     */
    public String getType() {
        return type;
    }

    /**
     * 设置对象或消息的类型标识。
     *
     * @param type 对象或消息的类型标识
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * 返回相应功能是否启用。
     *
     * @return 整型值
     */
    public int getEnabled() {
        return enabled;
    }

    /**
     * 设置相应功能是否启用。
     *
     * @param enabled 相应功能是否启用
     */
    public void setEnabled(int enabled) {
        this.enabled = enabled;
    }

    /**
     * 返回当前服务匹配的规则配置。
     *
     * @return 列表
     */
    public List<AuthRule> getRules() {
        return rules;
    }

    /**
     * 设置当前服务匹配的规则配置。
     *
     * @param rules 当前服务匹配的规则配置
     */
    public void setRules(List<AuthRule> rules) {
        this.rules = rules;
    }
}