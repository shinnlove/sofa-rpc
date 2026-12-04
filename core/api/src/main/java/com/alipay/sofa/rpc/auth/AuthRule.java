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
 * @version $Id: AuthRule.java, v 0.1 2019年04月11日 下午7:53 lepdou Exp $
 */
public class AuthRule {

    /** 对外使用的名称。 */
    private String             name;
    private String             mode;

    /** 相应功能是否启用。 */
    private int                enabled;

    /** 当前服务匹配的规则配置。 */
    private List<AuthRuleItem> ruleItems;

    /**
     * 判断 {@code enabled > 0} 是否成立。
     *
     * @return 判断成立时返回 true
     */
    public boolean enable() {
        return enabled > 0;
    }

    /**
     * 返回对外使用的名称。
     *
     * @return 文本值
     */
    public String getName() {
        return name;
    }

    /**
     * 设置对外使用的名称。
     *
     * @param name 对外使用的名称
     */
    public void setName(String name) {
        this.name = name;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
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
    public List<AuthRuleItem> getRuleItems() {
        return ruleItems;
    }

    /**
     * 设置当前服务匹配的规则配置。
     *
     * @param ruleItems 当前服务匹配的规则配置
     */
    public void setRuleItems(List<AuthRuleItem> ruleItems) {
        this.ruleItems = ruleItems;
    }
}