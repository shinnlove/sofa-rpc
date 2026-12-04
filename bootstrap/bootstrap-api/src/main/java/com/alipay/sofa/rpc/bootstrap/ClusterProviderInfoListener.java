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
package com.alipay.sofa.rpc.bootstrap;

import com.alipay.sofa.rpc.client.Cluster;
import com.alipay.sofa.rpc.client.ProviderGroup;
import com.alipay.sofa.rpc.listener.ProviderInfoListener;

import java.util.List;

/**
 * 连接订阅通知和消费者集群，把地址增加、删除及整组替换转发给当前 Cluster。
 * 实现入口见{@link #updateAllProviders}、{@link #updateProviders}。
 *
 * 集群服务端地址监听器
 *
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 */
public class ClusterProviderInfoListener implements ProviderInfoListener {

    /**
     * 当前服务引用的集群实例。
     *
     * Cluster of client
     */
    private final Cluster cluster;

    /**
     * 构造时保存当前服务引用的集群实例。
     *
     * @param cluster 当前服务引用的集群实例
     */
    public ClusterProviderInfoListener(Cluster cluster) {
        this.cluster = cluster;
    }

    /**
     * 把新出现的提供方接入当前地址或连接视图。
     *
     * @param group 实例所属分组
     * @see com.alipay.sofa.rpc.listener.ProviderInfoListener#addProvider
     */
    @Override
    public void addProvider(ProviderGroup group) {
        if (cluster != null) {
            boolean originalState = cluster.isAvailable();
            cluster.addProvider(group);
            cluster.checkStateChange(originalState);
        }
    }

    /**
     * 从当前视图移除已退出的提供方。
     *
     * @param group 实例所属分组
     * @see com.alipay.sofa.rpc.listener.ProviderInfoListener#removeProvider
     */
    @Override
    public void removeProvider(ProviderGroup group) {
        if (cluster != null) {
            boolean originalState = cluster.isAvailable();
            cluster.removeProvider(group);
            cluster.checkStateChange(originalState);
        }
    }

    /**
     * 用新的地址分组协调当前持有的实例信息。
     *
     * @param group 实例所属分组
     * @see com.alipay.sofa.rpc.listener.ProviderInfoListener#updateProviders
     */
    @Override
    public void updateProviders(ProviderGroup group) {
        if (cluster != null) {
            boolean originalState = cluster.isAvailable();
            cluster.updateProviders(group);
            cluster.checkStateChange(originalState);
        }
    }

    /**
     * 把整组快照交给当前消费者集群，后者负责更新地址与连接视图。
     *
     * @param groups 列表
     * @see com.alipay.sofa.rpc.listener.ProviderInfoListener#updateAllProviders
     */
    @Override
    public void updateAllProviders(List<ProviderGroup> groups) {
        if (cluster != null) {
            boolean originalState = cluster.isAvailable();
            cluster.updateAllProviders(groups);
            cluster.checkStateChange(originalState);
        }
    }
}
