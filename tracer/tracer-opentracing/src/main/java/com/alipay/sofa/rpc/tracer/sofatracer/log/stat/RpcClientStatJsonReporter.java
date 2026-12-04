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
package com.alipay.sofa.rpc.tracer.sofatracer.log.stat;

import com.alipay.sofa.rpc.tracer.sofatracer.log.tags.RpcSpanTags;

import java.util.Map;

/**
 * 聚合并输出 RPC 追踪统计，统计维度依具体客户端或服务端实现选择。
 *
 * RpcClientStatReporter
 *
 * @author <a href=mailto:guanchao.ygc@antfin.com>GuanChao Yang</a>
 */
public class RpcClientStatJsonReporter extends AbstractRpcStatJsonReporter {

    /**
     * 将{@code statTracerName, rollingPolicy, logReserveConfig} 传给父类，沿用父类的初始化流程。
     *
     * Instantiates a new Rpc client stat json reporter.
     *
     * @param statTracerName   the stat tracer name
     * @param rollingPolicy    the rolling policy
     * @param logReserveConfig the log reserve config
     */
    public RpcClientStatJsonReporter(String statTracerName, String rollingPolicy, String logReserveConfig) {
        super(statTracerName, rollingPolicy, logReserveConfig);
    }

    /**
     * 按 {@code RpcSpanTags.LOCAL_APP} 从 {@code tagsWithStr} 取得对应条目。
     *
     * @param tagsWithStr 键值映射
     * @return 文本值
     * @see com.alipay.sofa.rpc.tracer.sofatracer.log.stat.AbstractRpcStatJsonReporter#getFromApp
     */
    @Override
    public String getFromApp(Map<String, String> tagsWithStr) {
        return tagsWithStr.get(RpcSpanTags.LOCAL_APP);
    }

    /**
     * 按 {@code RpcSpanTags.REMOTE_APP} 从 {@code tagsWithStr} 取得对应条目。
     *
     * @param tagsWithStr 键值映射
     * @return 文本值
     * @see com.alipay.sofa.rpc.tracer.sofatracer.log.stat.AbstractRpcStatJsonReporter#getToApp
     */
    @Override
    public String getToApp(Map<String, String> tagsWithStr) {
        return tagsWithStr.get(RpcSpanTags.REMOTE_APP);
    }

    /**
     * 返回实例所属区域。
     *
     * @param tagsWithStr 键值映射
     * @return 文本值
     * @see com.alipay.sofa.rpc.tracer.sofatracer.log.stat.AbstractRpcStatJsonReporter#getZone
     */
    @Override
    public String getZone(Map<String, String> tagsWithStr) {
        //客户端统计的是 targetZone
        return tagsWithStr.get(RpcSpanTags.REMOTE_ZONE);
    }

}
