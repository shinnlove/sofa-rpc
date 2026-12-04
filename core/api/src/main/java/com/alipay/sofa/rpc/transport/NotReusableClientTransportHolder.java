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
package com.alipay.sofa.rpc.transport;

import com.alipay.sofa.rpc.ext.ExtensionLoaderFactory;
import com.alipay.sofa.rpc.log.Logger;
import com.alipay.sofa.rpc.log.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 在消费者侧描述、持有或操作传输，使上层能用统一契约向所选实例发送请求。
 * 具体处理见{@link #removeClientTransport}、{@link #size}。
 *
 * ClientTransport of same provider will not be reused.
 *
 * @author <a href=mailto:zhanggeng.zg@antfin.com>GengZhang</a>
 */
public class NotReusableClientTransportHolder implements ClientTransportHolder {
    /**
     * slf4j Logger for this class
     */
    private final static Logger                                         LOGGER        = LoggerFactory
                                                                                          .getLogger(NotReusableClientTransportHolder.class);

    /**
     * 长连接不复用的时候，一个ClientTransportConfig对应一个ClientTransport
     */
    private final ConcurrentMap<ClientTransportConfig, ClientTransport> allTransports = new ConcurrentHashMap<ClientTransportConfig, ClientTransport>();

    /**
     * 通过{@code ExtensionLoaderFactory.getExtensionLoader} 取得扩展加载器，
     * 通过{@code allTransports.putIfAbsent} 仅在键尚未登记时写入。
     *
     * @param config 当前对象使用的配置
     * @return {@code ClientTransport} 类型的返回结果
     * @see com.alipay.sofa.rpc.transport.ClientTransportHolder#getClientTransport
     */
    @Override
    public ClientTransport getClientTransport(ClientTransportConfig config) {

        ClientTransport transport = allTransports.get(config);
        if (transport == null) {
            transport = ExtensionLoaderFactory.getExtensionLoader(ClientTransport.class)
                .getExtension(config.getContainer(),
                    new Class[] { ClientTransportConfig.class },
                    new Object[] { config });
            ClientTransport old = allTransports.putIfAbsent(config, transport); // 保存唯一长连接
            if (old != null) {
                if (LOGGER.isWarnEnabled()) {
                    LOGGER.warn("Multiple threads init ClientTransport with same ClientTransportConfig!");
                }
                transport.destroy(); //如果同时有人插入，则使用第一个
                transport = old;
            }
        }
        return transport;
    }

    /**
     * 通过{@code allTransports.remove} 移除相应条目。
     *
     * @param clientTransport {@code ClientTransport} 类型的 {@code clientTransport}
     * @return 判断成立时返回 true
     * @see com.alipay.sofa.rpc.transport.ClientTransportHolder#removeClientTransport
     */
    @Override
    public boolean removeClientTransport(ClientTransport clientTransport) {
        if (clientTransport == null) {
            return false;
        }
        // 未开启长连接复用，可以销毁
        allTransports.remove(clientTransport.getConfig());
        return true;
    }

    /**
     * 返回 {@code allTransports} 当前包含的元素数量。
     *
     * @return 整型值
     * @see com.alipay.sofa.rpc.transport.ClientTransportHolder#size
     */
    @Override
    public int size() {
        return allTransports.size();
    }

    /**
     * 通过{@code allTransports.clear} 清空已有内容。
     *
     * @see com.alipay.sofa.rpc.base.Destroyable#destroy()
     */
    @Override
    public void destroy() {
        for (Map.Entry<ClientTransportConfig, ClientTransport> entrySet : allTransports.entrySet()) {
            ClientTransport clientTransport = entrySet.getValue();
            if (clientTransport.isAvailable()) {
                clientTransport.destroy();
            }
        }
        allTransports.clear();
    }

    @Override
    public void destroy(DestroyHook hook) {
        if (hook != null) {
            hook.preDestroy();
        }
        destroy();
        if (hook != null) {
            hook.postDestroy();
        }
    }
}
