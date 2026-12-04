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
package com.alipay.sofa.rpc.client.router;

import com.alipay.sofa.rpc.bootstrap.ConsumerBootstrap;
import com.alipay.sofa.rpc.client.AddressHolder;
import com.alipay.sofa.rpc.client.ProviderInfo;
import com.alipay.sofa.rpc.client.Router;
import com.alipay.sofa.rpc.common.RpcConstants;
import com.alipay.sofa.rpc.common.utils.CommonUtils;
import com.alipay.sofa.rpc.common.utils.StringUtils;
import com.alipay.sofa.rpc.config.ConsumerConfig;
import com.alipay.sofa.rpc.core.request.SofaRequest;
import com.alipay.sofa.rpc.ext.Extension;
import com.alipay.sofa.rpc.filter.AutoActive;

import java.util.List;

/**
 * 把集群当前持有的注册中心地址引入路由结果，后续调用在消费者进程内使用这份视图。
 * 实现入口见{@link #route}、{@link #needToLoad}。
 *
 * 从注册中心获取地址进行路由
 * <p>
 *
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 */
@Extension(value = "registry", order = -18000)
@AutoActive(consumerSide = true)
public class RegistryRouter extends Router {

    /**
     * 路由路径：注册中心
     *
     * @since 5.2.0
     */
    public static final String  RPC_REGISTRY_ROUTER = "REGISTRY";

    /**
     * 服务消费者配置
     */
    protected ConsumerBootstrap consumerBootstrap;

    /**
     * 准备注册中心客户端及其订阅资源，供随后发布或获取服务地址。
     *
     * @param consumerBootstrap 持有本次服务引用及集群的启动器
     * @see com.alipay.sofa.rpc.client.Router#init
     */
    @Override
    public void init(ConsumerBootstrap consumerBootstrap) {
        this.consumerBootstrap = consumerBootstrap;
    }

    /**
     * 根据当前服务配置判断本扩展是否应进入实际调用链。
     *
     * @param consumerBootstrap 持有本次服务引用及集群的启动器
     * @return 判断成立时返回 true
     * @see com.alipay.sofa.rpc.client.Router#needToLoad
     */
    @Override
    public boolean needToLoad(ConsumerBootstrap consumerBootstrap) {
        ConsumerConfig consumerConfig = consumerBootstrap.getConsumerConfig();
        // 不是直连，且从注册中心订阅配置
        return StringUtils.isEmpty(consumerConfig.getDirectUrl()) && consumerConfig.isSubscribe();
    }

    /**
     * 从集群 AddressHolder 读取默认地址组；前序路由已有候选时可直接沿用结果。
     *
     * @param request 待处理的请求
     * @param providerInfos 当前步骤使用的提供方列表
     * @return 列表
     * @see com.alipay.sofa.rpc.client.Router#route
     */
    @Override
    public List<ProviderInfo> route(SofaRequest request, List<ProviderInfo> providerInfos) {

        //has  address. FIXME
        if (CommonUtils.isNotEmpty(providerInfos)) {
            return providerInfos;
        }

        AddressHolder addressHolder = consumerBootstrap.getCluster().getAddressHolder();
        if (addressHolder != null) {
            List<ProviderInfo> current = addressHolder.getProviderInfos(RpcConstants.ADDRESS_DEFAULT_GROUP);
            if (providerInfos != null) {
                providerInfos.addAll(current);
            } else {
                providerInfos = current;
            }
        }
        recordRouterWay(RPC_REGISTRY_ROUTER);
        return providerInfos;
    }
}
