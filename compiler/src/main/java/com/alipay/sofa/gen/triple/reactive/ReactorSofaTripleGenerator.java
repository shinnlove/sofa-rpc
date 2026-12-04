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
package com.alipay.sofa.gen.triple.reactive;

import com.alipay.sofa.gen.base.AbstractGenerator;
import com.salesforce.jprotoc.ProtocPlugin;

/**
 * 根据 protobuf 服务和方法描述生成对应风格的 Triple 调用代码。
 */
public class ReactorSofaTripleGenerator extends AbstractGenerator {

    /**
     * 返回生成类型名称使用的前缀或后缀。
     *
     * @return 文本值
     * @see com.alipay.sofa.gen.base.AbstractGenerator#getClassPrefix
     */
    @Override
    protected String getClassPrefix() {
        return "ReactorSofa";
    }

    /**
     * 返回生成类型名称使用的前缀或后缀。
     *
     * @return 文本值
     * @see com.alipay.sofa.gen.base.AbstractGenerator#getClassSuffix
     */
    @Override
    protected String getClassSuffix() {
        return "Triple";
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            ProtocPlugin.generate(new ReactorSofaTripleGenerator());
        } else {
            ProtocPlugin.debug(new ReactorSofaTripleGenerator(), args[0]);
        }
    }
}
