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
package com.alipay.sofa.rpc.client.aft;

/**
 * 承载容错窗口的观测对象与评估结果，使调节任务可以按状态选择降权、恢复或忽略。
 *
 * 资源度量结果状态
 * 
 * @author <a href="mailto:lw111072@antfin.com">liangen</a>
 */
public enum MeasureState {

    /**健康*/
    HEALTH("health"),

    /**异常*/
    ABNORMAL("abnormal"),

    /**忽略*/
    IGNORE("ignore")

    ;

    /** 对外使用的名称。 */
    private final String name;

    /**
     * 构造时保存对外使用的名称。
     *
     * @param name 对外使用的名称
     */
    MeasureState(String name) {
        this.name = name;
    }

}