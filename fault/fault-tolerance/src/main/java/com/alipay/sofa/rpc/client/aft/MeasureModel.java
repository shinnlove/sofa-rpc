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

import com.alipay.sofa.rpc.common.struct.ConcurrentHashSet;

import java.util.ArrayList;
import java.util.List;

/**
 * 承载容错窗口的观测对象与评估结果，使调节任务可以按状态选择降权、恢复或忽略。
 * 具体处理见{@link #addInvocationStat}、{@link #removeInvocationStat}。
 *
 * 调控模型
 * 对指定应用和服务下的一系列Invocation的调控。
 *
 * @author <a href="mailto:lw111072@antfin.com">liangen</a>
 */
public class MeasureModel {

    /**
     * 应用名称。
     *
     * App name of measure model
     */
    private final String                            appName;

    /**
     * 当前服务标识或服务对象。
     *
     * service name of measure model
     */
    private final String                            service;

    /**
     * all dimension statics stats of measure model
     */
    private final ConcurrentHashSet<InvocationStat> stats = new ConcurrentHashSet<InvocationStat>();

    /**
     * 构造时保存应用名称和当前服务标识或服务对象。
     *
     * Instantiates a new Measure model.
     *
     * @param appName the app name
     * @param service the service
     */
    public MeasureModel(String appName, String service) {
        this.appName = appName;
        this.service = service;
    }

    /**
     * 委托 {@code stats.add} 处理并返回其结果。
     *
     * Add dimension boolean.
     *
     * @param statDimension the dimension
     * @return the boolean
     */
    public boolean addInvocationStat(InvocationStat statDimension) {
        return stats.add(statDimension);
    }

    /**
     * 在观测对象退出时移除相应的调用统计。
     *
     * Remove dimension.
     *
     * @param statDimension the dimension
     */
    public void removeInvocationStat(InvocationStat statDimension) {
        stats.remove(statDimension);
    }

    /**
     * 返回容器或文本是否为空的判断结果。
     *
     * Is empty boolean.
     *
     * @return the boolean
     */
    public boolean isEmpty() {
        return stats.isEmpty();
    }

    /**
     * Getter method for property <tt>stats</tt>.
     *
     * @return property value of stats
     */
    public List<InvocationStat> getInvocationStats() {
        return new ArrayList<InvocationStat>(stats);
    }

    /**
     * 返回应用名称。
     *
     * Getter method for property <tt>appName</tt>.
     *
     * @return property value of appName
     */
    public String getAppName() {
        return appName;
    }

    /**
     * 返回当前服务标识或服务对象。
     *
     * Getter method for property <tt>service</tt>.
     *
     * @return property value of service
     */
    public String getService() {
        return service;
    }

    /**
     * 比较{@code appName}、{@code service} 等成员以判断两个对象是否相等。
     *
     * @param o {@code Object} 类型的 {@code o}
     * @return 判断成立时返回 true
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        MeasureModel that = (MeasureModel) o;

        if (!appName.equals(that.appName)) {
            return false;
        }
        return service.equals(that.service);
    }

    /**
     * 为当前对象的相等性约定计算散列值，供基于散列的容器使用。
     *
     * @return 整型值
     */
    @Override
    public int hashCode() {
        int result = appName.hashCode();
        result = 31 * result + service.hashCode();
        return result;
    }

}