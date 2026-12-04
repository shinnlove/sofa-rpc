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
package com.alipay.sofa.rpc.hystrix;

import com.alipay.sofa.rpc.common.RpcConfigs;
import com.alipay.sofa.rpc.common.RpcConstants;
import com.alipay.sofa.rpc.common.utils.StringUtils;
import com.alipay.sofa.rpc.config.AbstractInterfaceConfig;
import com.alipay.sofa.rpc.config.ConsumerConfig;
import com.alipay.sofa.rpc.core.exception.SofaRpcException;
import com.alipay.sofa.rpc.core.request.SofaRequest;
import com.alipay.sofa.rpc.core.response.SofaResponse;
import com.alipay.sofa.rpc.ext.Extension;
import com.alipay.sofa.rpc.filter.AutoActive;
import com.alipay.sofa.rpc.filter.Filter;
import com.alipay.sofa.rpc.filter.FilterInvoker;
import com.alipay.sofa.rpc.log.Logger;
import com.alipay.sofa.rpc.log.LoggerFactory;

/**
 * 消费者的可选熔断过滤器。按调用方式选用同步或 Future 命令，参数和类路径共同决定是否启用。
 *
 * Hystrix instrumentation
 *
 * @author <a href=mailto:scienjus@gmail.com>ScienJus</a>
 */
@Extension("hystrix")
@AutoActive(consumerSide = true)
public class HystrixFilter extends Filter {

    private final static Logger LOGGER = LoggerFactory.getLogger(HystrixFilter.class);

    /**
     * 检查消费者侧、显式或全局启用参数，以及 Hystrix 依赖是否可用。
     *
     * @param invoker 承接后续调用的执行入口
     * @return 判断成立时返回 true
     * @see com.alipay.sofa.rpc.filter.Filter#needToLoad
     */
    @Override
    public boolean needToLoad(FilterInvoker invoker) {
        AbstractInterfaceConfig config = invoker.getConfig();
        // 只支持 consumer 侧
        if (!isConsumerSide(config)) {
            if (LOGGER.isWarnEnabled(config.getAppName())) {
                LOGGER.warnWithApp(config.getAppName(), "HystrixFilter is not allowed on provider, interfaceId: {}",
                    config.getInterfaceId());
            }
            return false;
        }
        if (!isHystrixEnabled(config)) {
            return false;
        }
        if (!isHystrixOnClasspath()) {
            if (LOGGER.isWarnEnabled(config.getAppName())) {
                LOGGER
                    .warnWithApp(config.getAppName(),
                        "HystrixFilter is disabled because 'com.netflix.hystrix:hystrix-core' does not exist on the classpath");
            }
            return false;
        }
        return true;
    }

    /**
     * 同步请求交给 SofaHystrixCommand，Future 请求交给异步命令；其他调用方式直接继续执行原过滤器链。
     *
     * @param invoker 承接后续调用的执行入口
     * @param request 待处理的请求
     * @return 携带业务结果或错误信息的 RPC 响应
     * @throws SofaRpcException RPC 调用或框架处理失败
     * @see com.alipay.sofa.rpc.filter.Filter#invoke
     */
    @Override
    public SofaResponse invoke(FilterInvoker invoker, SofaRequest request) throws SofaRpcException {
        SofaHystrixInvokable command;
        if (RpcConstants.INVOKER_TYPE_SYNC.equals(request.getInvokeType())) {
            command = new SofaHystrixCommand(invoker, request);
        } else if (RpcConstants.INVOKER_TYPE_FUTURE.equals(request.getInvokeType())) {
            command = new SofaAsyncHystrixCommand(invoker, request);
        } else {
            return invoker.invoke(request);
        }
        return command.invoke();
    }

    private boolean isConsumerSide(AbstractInterfaceConfig config) {
        return config instanceof ConsumerConfig;
    }

    private boolean isHystrixEnabled(AbstractInterfaceConfig config) {
        String consumerHystrixEnabled = config.getParameter(HystrixConstants.SOFA_HYSTRIX_ENABLED);
        if (StringUtils.isNotBlank(consumerHystrixEnabled)) {
            return Boolean.valueOf(consumerHystrixEnabled);
        }
        return RpcConfigs.getOrDefaultValue(HystrixConstants.SOFA_HYSTRIX_ENABLED, false);
    }

    private boolean isHystrixOnClasspath() {
        try {
            Class.forName("com.netflix.hystrix.HystrixCommand");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
