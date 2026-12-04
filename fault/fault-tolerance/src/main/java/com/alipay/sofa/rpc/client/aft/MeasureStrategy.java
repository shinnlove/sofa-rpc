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

import com.alipay.sofa.rpc.ext.Extensible;

/**
 * 定义时间窗口容错的可替换策略，分别承担测量、决策和节点调节的不同步骤。
 * 具体处理见{@link #removeMeasureModel}、{@link #buildMeasureModel}。
 *
 * Measure Strategy.
 *
 * @author <a href="mailto:lw111072@antfin.com">liangen</a>
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 */
@Extensible(singleton = false)
public interface MeasureStrategy {

    /**
     * Do measure by MeasureModel
     *
     * @param measureModel MeasureModel
     * @return MeasureResult
     */
    MeasureResult measure(MeasureModel measureModel);

    /**
     * Build measure model by invocation statistics
     *
     * @param invocationStat invocation statistics
     * @return MeasureModel
     */
    MeasureModel buildMeasureModel(InvocationStat invocationStat);

    /**
     * 在观测目标退出时从调节器中撤下对应窗口模型。
     *
     * Remove measure model by invocation statistics
     *
     * @param invocationStat invocation statistics
     * @return MeasureModel
     */
    MeasureModel removeMeasureModel(InvocationStat invocationStat);

}