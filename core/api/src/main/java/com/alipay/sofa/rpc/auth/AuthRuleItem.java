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

/**
 * 表示服务授权规则中的结构化配置，规则、分组和条件在模型层组合。
 *
 * @author lepdou
 * @version $Id: AuthRuleItem.java, v 0.1 2019年04月11日 下午7:53 lepdou Exp $
 */
public class AuthRuleItem {

    /** 对象或消息的类型标识。 */
    private String type;
    private String field;
    private String operation;

    /** 当前操作所用的键或值。 */
    private String value;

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

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    /**
     * 返回当前操作所用的键或值。
     *
     * @return 文本值
     */
    public String getValue() {
        return value;
    }

    /**
     * 设置当前操作所用的键或值。
     *
     * @param value 当前操作所用的键或值
     */
    public void setValue(String value) {
        this.value = value;
    }
}