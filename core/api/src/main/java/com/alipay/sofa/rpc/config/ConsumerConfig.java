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
package com.alipay.sofa.rpc.config;

import com.alipay.sofa.rpc.api.GenericService;
import com.alipay.sofa.rpc.bootstrap.Bootstraps;
import com.alipay.sofa.rpc.bootstrap.ConsumerBootstrap;
import com.alipay.sofa.rpc.client.Router;
import com.alipay.sofa.rpc.common.RpcConstants;
import com.alipay.sofa.rpc.common.annotation.Unstable;
import com.alipay.sofa.rpc.common.utils.ClassUtils;
import com.alipay.sofa.rpc.common.utils.CommonUtils;
import com.alipay.sofa.rpc.common.utils.ExceptionUtils;
import com.alipay.sofa.rpc.common.utils.StringUtils;
import com.alipay.sofa.rpc.core.invoke.SofaResponseCallback;
import com.alipay.sofa.rpc.listener.ChannelListener;
import com.alipay.sofa.rpc.listener.ConsumerStateListener;
import com.alipay.sofa.rpc.listener.ProviderInfoListener;

import java.io.Serializable;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static com.alipay.sofa.rpc.common.RpcConfigs.getBooleanValue;
import static com.alipay.sofa.rpc.common.RpcConfigs.getIntValue;
import static com.alipay.sofa.rpc.common.RpcConfigs.getListValue;
import static com.alipay.sofa.rpc.common.RpcConfigs.getStringValue;
import static com.alipay.sofa.rpc.common.RpcOptions.CONSUMER_REJECTED_EXECUTION_POLICY;
import static com.alipay.sofa.rpc.common.RpcOptions.CONSUMER_ADDRESS_HOLDER;
import static com.alipay.sofa.rpc.common.RpcOptions.CONSUMER_ADDRESS_WAIT;
import static com.alipay.sofa.rpc.common.RpcOptions.CONSUMER_CHECK;
import static com.alipay.sofa.rpc.common.RpcOptions.CONSUMER_CLUSTER;
import static com.alipay.sofa.rpc.common.RpcOptions.CONSUMER_CONCURRENTS;
import static com.alipay.sofa.rpc.common.RpcOptions.CONSUMER_CONNECTION_HOLDER;
import static com.alipay.sofa.rpc.common.RpcOptions.CONSUMER_CONNECTION_NUM;
import static com.alipay.sofa.rpc.common.RpcOptions.CONSUMER_CONNECT_TIMEOUT;
import static com.alipay.sofa.rpc.common.RpcOptions.CONSUMER_DISCONNECT_TIMEOUT;
import static com.alipay.sofa.rpc.common.RpcOptions.CONSUMER_HEARTBEAT_PERIOD;
import static com.alipay.sofa.rpc.common.RpcOptions.CONSUMER_INJVM;
import static com.alipay.sofa.rpc.common.RpcOptions.CONSUMER_INVOKE_TYPE;
import static com.alipay.sofa.rpc.common.RpcOptions.CONSUMER_LAZY;
import static com.alipay.sofa.rpc.common.RpcOptions.CONSUMER_LOAD_BALANCER;
import static com.alipay.sofa.rpc.common.RpcOptions.CONSUMER_RECONNECT_PERIOD;
import static com.alipay.sofa.rpc.common.RpcOptions.CONSUMER_REPEATED_REFERENCE_LIMIT;
import static com.alipay.sofa.rpc.common.RpcOptions.CONSUMER_RETRIES;
import static com.alipay.sofa.rpc.common.RpcOptions.CONSUMER_ROUTERS;
import static com.alipay.sofa.rpc.common.RpcOptions.CONSUMER_STICKY;
import static com.alipay.sofa.rpc.common.RpcOptions.DEFAULT_PROTOCOL;

/**
 * 集中保存服务引用的协议、订阅方式、超时和方法级参数。业务从 {@link #refer()} 获取实现接口的客户端代理。
 *
 * 服务消费者配置
 *
 * @param <T> the type parameter
 * @author <a href=mailto:zhanggeng.zg@antfin.com>GengZhang</a>
 */
public class ConsumerConfig<T> extends AbstractInterfaceConfig<T, ConsumerConfig<T>> implements Serializable {

    /**
     * The constant serialVersionUID.
     */
    private static final long                       serialVersionUID        = 4244077707655448146L;

    /**
     * 调用的协议
     */
    protected String                                protocol                = getStringValue(DEFAULT_PROTOCOL);

    /**
     * 直连调用地址
     */
    protected String                                directUrl;

    /**
     * 是否泛化调用
     */
    protected boolean                               generic;

    /**
     * 是否异步调用
     */
    protected String                                invokeType              = getStringValue(CONSUMER_INVOKE_TYPE);

    /**
     * 连接超时时间
     */
    protected int                                   connectTimeout          = getIntValue(CONSUMER_CONNECT_TIMEOUT);

    /**
     * 关闭超时时间（如果还有请求，会等待请求结束或者超时）
     */
    protected int                                   disconnectTimeout       = getIntValue(CONSUMER_DISCONNECT_TIMEOUT);

    /**
     * 集群处理，默认是failover
     */
    protected String                                cluster                 = getStringValue(CONSUMER_CLUSTER);

    /**
     * The ConnectionHolder 连接管理器
     */
    protected String                                connectionHolder        = getStringValue(CONSUMER_CONNECTION_HOLDER);

    /**
     * 地址管理器
     */
    protected String                                addressHolder           = getStringValue(CONSUMER_ADDRESS_HOLDER);

    /**
     * 负载均衡
     */
    protected String                                loadBalancer            = getStringValue(CONSUMER_LOAD_BALANCER);

    /**
     * 是否延迟建立长连接（第一次调用时新建，注意此参数可能和check冲突，开启check后lazy自动失效）
     *
     * @see ConsumerConfig#check
     */
    protected boolean                               lazy                    = getBooleanValue(CONSUMER_LAZY);

    /**
     * 粘滞连接，一个断开才选下一个
     * change transport when current is disconnected
     */
    protected boolean                               sticky                  = getBooleanValue(CONSUMER_STICKY);

    /**
     * 是否jvm内部调用（provider和consumer配置在同一个jvm内，则走本地jvm内部，不走远程）
     */
    protected boolean                               inJVM                   = getBooleanValue(CONSUMER_INJVM);

    /**
     * 是否强依赖（即没有服务节点就启动失败，注意此参数可能和lazy冲突，开启check后lazy自动失效)
     *
     * @see ConsumerConfig#lazy
     */
    protected boolean                               check                   = getBooleanValue(CONSUMER_CHECK);

    /**
     * 长连接个数，不是所有的框架都支持一个地址多个长连接
     */
    protected int                                   connectionNum           = getIntValue(CONSUMER_CONNECTION_NUM);

    /**
     * Consumer给Provider发心跳的间隔
     */
    protected int                                   heartbeatPeriod         = getIntValue(CONSUMER_HEARTBEAT_PERIOD);

    /**
     * Consumer给Provider重连的间隔
     */
    protected int                                   reconnectPeriod         = getIntValue(CONSUMER_RECONNECT_PERIOD);

    /**
     * 默认回调线程池满时的拒绝策略，可用值：
     *  DISCARD：默认丢弃 
     *  CALLER_RUNS：IO 线程继续执行任务
     *  CALLER_HANDLE_EXCEPTION：IO 线程执行异常回调任务
     */
    protected String                                rejectedExecutionPolicy = getStringValue(CONSUMER_REJECTED_EXECUTION_POLICY);

    /**
     * 路由配置别名
     */
    protected List<String>                          router                  = new ArrayList<String>(
                                                                                getListValue(CONSUMER_ROUTERS));

    /**
     * 路由规则引用，多个用英文逗号隔开。List<Router>
     */
    protected transient List<Router>                routerRef;

    /**
     * 返回值之前的listener,处理结果或者异常
     */
    protected transient SofaResponseCallback        onReturn;

    /**
     * 连接事件监听器实例，连接或者断开时触发
     */
    @Unstable
    protected transient List<ChannelListener>       onConnect;

    /**
     * 客户端状态变化监听器实例，状态可用和不可以时触发
     */
    @Unstable
    protected transient List<ConsumerStateListener> onAvailable;

    /**
     * 启动器
     */
    protected String                                bootstrap;

    /**
     * 等待地址获取时间(毫秒)，-1表示等到拿到地址位置
     */
    protected int                                   addressWait             = getIntValue(CONSUMER_ADDRESS_WAIT);

    /**
     * 同一个服务（接口协议uniqueId相同）的最大引用次数，防止由于代码bug导致重复引用，每次引用都会生成一个代理类对象，-1表示不检查
     *
     * @since 5.2.0
     */
    protected int                                   repeatedReferLimit      = getIntValue(CONSUMER_REPEATED_REFERENCE_LIMIT);

    /*-------- 下面是方法级可覆盖配置 --------*/
    /**
     * 客户端调用超时时间(毫秒)
     */
    protected int                                   timeout                 = -1;

    /**
     * The Retries. 失败后重试次数
     */
    protected int                                   retries                 = getIntValue(CONSUMER_RETRIES);

    /**
     * 接口下每方法的最大可并行执行请求数，配置-1关闭并发过滤器，等于0表示开启过滤但是不限制
     */
    protected int                                   concurrents             = getIntValue(CONSUMER_CONCURRENTS);

    /*---------- 参数配置项结束 ------------*/

    /**
     * 服务消费者启动类
     */
    private transient ConsumerBootstrap<T>          consumerBootstrap;

    /**
     * 服务列表的listener
     */
    private transient volatile ProviderInfoListener providerInfoListener;

    /**
     * 由当前对象的关键标识构造查找键，供缓存、配置或分发表使用。
     *
     * Build key.
     *
     * @return the string
     * @see com.alipay.sofa.rpc.config.AbstractInterfaceConfig#buildKey
     */
    @Override
    public String buildKey() {
        return protocol + "://" + this.getInterfaceId() + ":" + uniqueId;
    }

    /**
     * Gets proxy class.
     *
     * @return the proxyClass
     */
    @Override
    public Class<?> getProxyClass() {
        if (proxyClass != null) {
            return proxyClass;
        }
        if (generic) {
            return GenericService.class;
        }
        try {
            if (StringUtils.isNotBlank(interfaceId)) {
                this.proxyClass = ClassUtils.forName(interfaceId);
                if (!RpcConstants.PROTOCOL_TYPE_TRIPLE.equals(protocol) && !proxyClass.isInterface()) {
                    throw ExceptionUtils.buildRuntime("consumer.interface",
                        interfaceId, "interfaceId must set interface class, not implement class");
                }
            } else {
                throw ExceptionUtils.buildRuntime("consumer.interface",
                    "null", "interfaceId must be not null");
            }
        } catch (RuntimeException t) {
            throw new IllegalStateException(t.getMessage(), t);
        }
        return proxyClass;
    }

    /**
     * 返回当前使用的通信协议。
     *
     * Gets protocol.
     *
     * @return the protocol
     */
    public String getProtocol() {
        return protocol;
    }

    /**
     * 设置当前使用的通信协议。
     *
     * Sets protocol.
     *
     * @param protocol the protocol
     * @return the protocol
     */
    public ConsumerConfig<T> setProtocol(String protocol) {
        this.protocol = protocol;
        return this;
    }

    /**
     * 返回绕过外部服务发现时指定的目标地址。
     *
     * Gets directUrl.
     *
     * @return the directUrl
     */
    public String getDirectUrl() {
        return directUrl;
    }

    /**
     * 设置绕过外部服务发现时指定的目标地址。
     *
     * Sets directUrl.
     *
     * @param directUrl the directUrl
     * @return the directUrl
     */
    public ConsumerConfig<T> setDirectUrl(String directUrl) {
        this.directUrl = directUrl;
        return this;
    }

    /**
     * 判断当前配置是否启用泛化调用。
     *
     * Is generic boolean.
     *
     * @return the boolean
     */
    public boolean isGeneric() {
        return generic;
    }

    /**
     * 设置是否泛化调用。
     *
     * Sets generic.
     *
     * @param generic the generic
     * @return the generic
     */
    public ConsumerConfig<T> setGeneric(boolean generic) {
        this.generic = generic;
        return this;
    }

    /**
     * 返回同步、异步或单向等调用方式。
     *
     * Gets invoke type.
     *
     * @return the invoke type
     */
    public String getInvokeType() {
        return invokeType;
    }

    /**
     * 设置同步、异步或单向等调用方式。
     *
     * Sets invoke type.
     *
     * @param invokeType the invoke type
     * @return the invoke type
     */
    public ConsumerConfig<T> setInvokeType(String invokeType) {
        this.invokeType = invokeType;
        return this;
    }

    /**
     * 返回连接或调用的超时设置，单位为毫秒。
     *
     * Gets connect timeout.
     *
     * @return the connect timeout
     */
    public int getConnectTimeout() {
        return connectTimeout;
    }

    /**
     * 设置连接或调用的超时设置，单位为毫秒。
     *
     * Sets connect timeout.
     *
     * @param connectTimeout the connect timeout
     * @return the connect timeout
     */
    public ConsumerConfig<T> setConnectTimeout(int connectTimeout) {
        this.connectTimeout = connectTimeout;
        return this;
    }

    /**
     * 返回关闭超时时间（如果还有请求，会等待请求结束或者超时）。
     *
     * Gets disconnect timeout.
     *
     * @return the disconnect timeout
     */
    public int getDisconnectTimeout() {
        return disconnectTimeout;
    }

    /**
     * 设置关闭超时时间（如果还有请求，会等待请求结束或者超时）。
     *
     * Sets disconnect timeout.
     *
     * @param disconnectTimeout the disconnect timeout
     * @return the disconnect timeout
     */
    public ConsumerConfig<T> setDisconnectTimeout(int disconnectTimeout) {
        this.disconnectTimeout = disconnectTimeout;
        return this;
    }

    /**
     * 返回当前服务引用的集群实例。
     *
     * Gets cluster.
     *
     * @return the cluster
     */
    public String getCluster() {
        return cluster;
    }

    /**
     * 设置当前服务引用的集群实例。
     *
     * Sets cluster.
     *
     * @param cluster the cluster
     * @return the cluster
     */
    public ConsumerConfig<T> setCluster(String cluster) {
        this.cluster = cluster;
        return this;
    }

    /**
     * 返回首次调用失败后允许再尝试的次数。
     *
     * Gets retries.
     *
     * @return the retries
     */
    public int getRetries() {
        return retries;
    }

    /**
     * 设置首次调用失败后允许再尝试的次数。
     *
     * Sets retries.
     *
     * @param retries the retries
     * @return the retries
     */
    public ConsumerConfig<T> setRetries(int retries) {
        this.retries = retries;
        return this;
    }

    /**
     * 返回由提供方定位客户端传输的连接管理对象。
     *
     * Gets connection holder.
     *
     * @return the connection holder
     */
    public String getConnectionHolder() {
        return connectionHolder;
    }

    /**
     * 设置由提供方定位客户端传输的连接管理对象。
     *
     * Sets connection holder.
     *
     * @param connectionHolder the connection holder
     * @return the connection holder
     */
    public ConsumerConfig<T> setConnectionHolder(String connectionHolder) {
        this.connectionHolder = connectionHolder;
        return this;
    }

    /**
     * 返回消费者本地的提供方地址视图。
     *
     * Gets address holder.
     *
     * @return the address holder
     */
    public String getAddressHolder() {
        return addressHolder;
    }

    /**
     * 设置消费者本地的提供方地址视图。
     *
     * Sets address holder.
     *
     * @param addressHolder the address holder
     * @return the address holder
     */
    public ConsumerConfig<T> setAddressHolder(String addressHolder) {
        this.addressHolder = addressHolder;
        return this;
    }

    /**
     * 返回从候选节点中选择目标的均衡策略。
     *
     * Gets load balancer.
     *
     * @return the load balancer
     */
    public String getLoadBalancer() {
        return loadBalancer;
    }

    /**
     * 设置从候选节点中选择目标的均衡策略。
     *
     * Sets load balancer.
     *
     * @param loadBalancer the load balancer
     * @return the load balancer
     */
    public ConsumerConfig<T> setLoadBalancer(String loadBalancer) {
        this.loadBalancer = loadBalancer;
        return this;
    }

    /**
     * 判断是否延迟建立长连接（第一次调用时新建，注意此参数可能和check冲突，开启check后lazy自动失效）。
     *
     * Is lazy boolean.
     *
     * @return the boolean
     */
    public boolean isLazy() {
        return lazy;
    }

    /**
     * 设置是否延迟建立长连接（第一次调用时新建，注意此参数可能和check冲突，开启check后lazy自动失效）。
     *
     * Sets lazy.
     *
     * @param lazy the lazy
     * @return the lazy
     */
    public ConsumerConfig<T> setLazy(boolean lazy) {
        this.lazy = lazy;
        return this;
    }

    /**
     * 返回粘滞连接，一个断开才选下一个。
     *
     * Is sticky boolean.
     *
     * @return the boolean
     */
    public boolean isSticky() {
        return sticky;
    }

    /**
     * 设置粘滞连接，一个断开才选下一个。
     *
     * Sets sticky.
     *
     * @param sticky the sticky
     * @return the sticky
     */
    public ConsumerConfig<T> setSticky(boolean sticky) {
        this.sticky = sticky;
        return this;
    }

    /**
     * 判断是否jvm内部调用（provider和consumer配置在同一个jvm内，则走本地jvm内部，不走远程）。
     *
     * Is in jvm boolean.
     *
     * @return the boolean
     */
    public boolean isInJVM() {
        return inJVM;
    }

    /**
     * 设置是否jvm内部调用（provider和consumer配置在同一个jvm内，则走本地jvm内部，不走远程）。
     *
     * Sets in jvm.
     *
     * @param inJVM the in jvm
     * @return the in jvm
     */
    public ConsumerConfig<T> setInJVM(boolean inJVM) {
        this.inJVM = inJVM;
        return this;
    }

    /**
     * 判断是否强依赖（即没有服务节点就启动失败，注意此参数可能和lazy冲突，开启check后lazy自动失效)。
     *
     * Is check boolean.
     *
     * @return the boolean
     */
    public boolean isCheck() {
        return check;
    }

    /**
     * 设置是否强依赖（即没有服务节点就启动失败，注意此参数可能和lazy冲突，开启check后lazy自动失效)。
     *
     * Sets check.
     *
     * @param check the check
     * @return the check
     */
    public ConsumerConfig<T> setCheck(boolean check) {
        this.check = check;
        return this;
    }

    /**
     * 返回长连接个数，不是所有的框架都支持一个地址多个长连接。
     *
     * Gets connectionNum.
     *
     * @return the connectionNum
     */
    public int getConnectionNum() {
        return connectionNum;
    }

    /**
     * 设置长连接个数，不是所有的框架都支持一个地址多个长连接。
     *
     * Sets connectionNum.
     *
     * @param connectionNum the connectionNum
     * @return the connectionNum
     */
    public ConsumerConfig<T> setConnectionNum(int connectionNum) {
        this.connectionNum = connectionNum;
        return this;
    }

    /**
     * 返回Consumer给Provider发心跳的间隔。
     *
     * Gets heartbeatPeriod.
     *
     * @return the heartbeatPeriod
     */
    public int getHeartbeatPeriod() {
        return heartbeatPeriod;
    }

    /**
     * 设置Consumer给Provider发心跳的间隔。
     *
     * Sets heartbeatPeriod.
     *
     * @param heartbeatPeriod the heartbeatPeriod
     * @return the heartbeatPeriod
     */
    public ConsumerConfig<T> setHeartbeatPeriod(int heartbeatPeriod) {
        this.heartbeatPeriod = heartbeatPeriod;
        return this;
    }

    /**
     * 返回Consumer给Provider重连的间隔。
     *
     * Gets reconnectPeriod.
     *
     * @return the reconnectPeriod
     */
    public int getReconnectPeriod() {
        return reconnectPeriod;
    }

    /**
     * 设置Consumer给Provider重连的间隔。
     *
     * Sets reconnectPeriod.
     *
     * @param reconnectPeriod the reconnectPeriod
     * @return the reconnectPeriod
     */
    public ConsumerConfig<T> setReconnectPeriod(int reconnectPeriod) {
        this.reconnectPeriod = reconnectPeriod;
        return this;
    }

    /**
     * 返回线程池拒绝执行任务时的处理策略。
     *
     * Gets rejected execution policy.
     *
     * @return the rejected execution policy
     */
    public String getRejectedExecutionPolicy() {
        return rejectedExecutionPolicy;
    }

    /**
     * 设置线程池拒绝执行任务时的处理策略。
     *
     * Sets rejected execution policy.
     *
     * @param rejectedExecutionPolicy the rejected execution policy
     * @return the rejected execution policy
     */
    public ConsumerConfig<T> setRejectedExecutionPolicy(String rejectedExecutionPolicy) {
        this.rejectedExecutionPolicy = rejectedExecutionPolicy;
        return this;
    }

    /**
     * 返回路由配置别名。
     *
     * Gets router.
     *
     * @return the router
     */
    public List<String> getRouter() {
        return router;
    }

    /**
     * 设置路由配置别名。
     *
     * Sets router.
     *
     * @param router the router
     * @return the router
     */
    public ConsumerConfig<T> setRouter(List<String> router) {
        this.router = router;
        return this;
    }

    /**
     * 通过{@code this.router.addAll} 合并一组元素。
     *
     * Add router.
     *
     * @param router the add router
     */
    public void addRouter(List<String> router) {
        if (this.router == null) {
            this.router = new ArrayList<>();
        }
        this.router.addAll(router);
    }

    /**
     * 返回路由规则引用，多个用英文逗号隔开。List。
     *
     * Gets routerRef.
     *
     * @return the routerRef
     */
    public List<Router> getRouterRef() {
        return routerRef;
    }

    /**
     * 设置路由规则引用，多个用英文逗号隔开。List。
     *
     * Sets routerRef.
     *
     * @param routerRef the routerRef
     * @return the routerRef
     */
    public ConsumerConfig<T> setRouterRef(List<Router> routerRef) {
        this.routerRef = routerRef;
        return this;
    }

    /**
     * 返回返回值之前的listener,处理结果或者异常。
     *
     * Gets on return.
     *
     * @return the on return
     */
    public SofaResponseCallback getOnReturn() {
        return onReturn;
    }

    /**
     * 设置返回值之前的listener,处理结果或者异常。
     *
     * Sets on return.
     *
     * @param onReturn the on return
     * @return the on return
     */
    public ConsumerConfig<T> setOnReturn(SofaResponseCallback onReturn) {
        this.onReturn = onReturn;
        return this;
    }

    /**
     * 返回连接事件监听器实例，连接或者断开时触发。
     *
     * Gets on connect.
     *
     * @return the on connect
     */
    public List<ChannelListener> getOnConnect() {
        return onConnect;
    }

    /**
     * 设置连接事件监听器实例，连接或者断开时触发。
     *
     * Sets on connect.
     *
     * @param onConnect the on connect
     * @return the on connect
     */
    public ConsumerConfig<T> setOnConnect(List<ChannelListener> onConnect) {
        this.onConnect = onConnect;
        return this;
    }

    /**
     * 返回客户端状态变化监听器实例，状态可用和不可以时触发。
     *
     * Gets on available.
     *
     * @return the on available
     */
    public List<ConsumerStateListener> getOnAvailable() {
        return onAvailable;
    }

    /**
     * 设置客户端状态变化监听器实例，状态可用和不可以时触发。
     *
     * Sets on available.
     *
     * @param onAvailable the on available
     * @return the on available
     */
    public ConsumerConfig<T> setOnAvailable(List<ConsumerStateListener> onAvailable) {
        this.onAvailable = onAvailable;
        return this;
    }

    /**
     * 返回此操作的超时设置。
     *
     * Gets timeout.
     *
     * @return the timeout
     */
    public int getTimeout() {
        return timeout;
    }

    /**
     * 设置此操作的超时设置。
     *
     * Sets timeout.
     *
     * @param timeout the timeout
     * @return the timeout
     */
    public ConsumerConfig<T> setTimeout(int timeout) {
        this.timeout = timeout;
        return this;
    }

    /**
     * 返回接口下每方法的最大可并行执行请求数，配置-1关闭并发过滤器，等于0表示开启过滤但是不限制。
     *
     * Gets concurrents.
     *
     * @return the concurrents
     */
    public int getConcurrents() {
        return concurrents;
    }

    /**
     * 设置接口下每方法的最大可并行执行请求数，配置-1关闭并发过滤器，等于0表示开启过滤但是不限制。
     *
     * Sets concurrents.
     *
     * @param concurrents the concurrents
     * @return the concurrents
     */
    public ConsumerConfig<T> setConcurrents(int concurrents) {
        this.concurrents = concurrents;
        return this;
    }

    /**
     * 返回当前组件的启动器。
     *
     * Gets bootstrap.
     *
     * @return the bootstrap
     */
    public String getBootstrap() {
        return bootstrap;
    }

    /**
     * 设置当前组件的启动器。
     *
     * Sets bootstrap.
     *
     * @param bootstrap the bootstrap
     * @return the bootstrap
     */
    public ConsumerConfig<T> setBootstrap(String bootstrap) {
        this.bootstrap = bootstrap;
        return this;
    }

    /**
     * 返回等待地址获取时间(毫秒)，-1表示等到拿到地址位置。
     *
     * Gets address wait.
     *
     * @return the address wait
     */
    public int getAddressWait() {
        return addressWait;
    }

    /**
     * 设置等待地址获取时间(毫秒)，-1表示等到拿到地址位置。
     *
     * Sets address wait.
     *
     * @param addressWait the address wait
     * @return the address wait
     */
    public ConsumerConfig<T> setAddressWait(int addressWait) {
        this.addressWait = addressWait;
        return this;
    }

    /**
     * 返回同一服务允许重复引用的数量上限。
     *
     * Gets max proxy count.
     *
     * @return the max proxy count
     */
    public int getRepeatedReferLimit() {
        return repeatedReferLimit;
    }

    /**
     * 设置同一服务允许重复引用的数量上限。
     *
     * Sets max proxy count.
     *
     * @param repeatedReferLimit the max proxy count
     * @return the max proxy count
     */
    public ConsumerConfig<T> setRepeatedReferLimit(int repeatedReferLimit) {
        this.repeatedReferLimit = repeatedReferLimit;
        return this;
    }

    @Override
    public boolean hasTimeout() {
        if (timeout > 0) {
            return true;
        }
        if (CommonUtils.isNotEmpty(methods)) {
            for (MethodConfig methodConfig : methods.values()) {
                if (methodConfig.getTimeout() != null && methodConfig.getTimeout() > 0) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 是否有并发控制需求，有就打开过滤器
     * 配置-1关闭并发过滤器，等于0表示开启过滤但是不限制
     *
     * @return 是否配置了concurrents boolean
     */
    @Override
    public boolean hasConcurrents() {
        if (concurrents > 0) {
            return true;
        }
        if (CommonUtils.isNotEmpty(methods)) {
            for (MethodConfig methodConfig : methods.values()) {
                if (methodConfig.getConcurrents() != null
                    && methodConfig.getConcurrents() > 0) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 得到方法的重试次数，默认接口配置
     *
     * @param methodName 方法名
     * @return 方法的重试次数 method retries
     */
    public int getMethodRetries(String methodName) {
        return (Integer) getMethodConfigValue(methodName, RpcConstants.CONFIG_KEY_RETRIES,
            getRetries());
    }

    /**
     * Gets the timeout corresponding to the method name
     *
     * @param methodName the method name
     * @return the time out
     */
    public int getMethodTimeout(String methodName) {
        Object methodTimeout = getMethodConfigValue(methodName, RpcConstants.CONFIG_KEY_TIMEOUT);
        if (methodTimeout == null || ((Integer) methodTimeout) == 0) {
            return getTimeout();
        }
        return (Integer) methodTimeout;
    }

    /**
     * 得到方法名对应的自定义参数列表
     *
     * @param methodName 方法名，不支持重载
     * @return method onReturn
     */
    public SofaResponseCallback getMethodOnreturn(String methodName) {
        return (SofaResponseCallback) getMethodConfigValue(methodName, RpcConstants.CONFIG_KEY_ONRETURN,
            getOnReturn());
    }

    /**
     * Gets the call type corresponding to the method name
     *
     * @param methodName the method name
     * @return the call type
     */
    public String getMethodInvokeType(String methodName) {
        return (String) getMethodConfigValue(methodName, RpcConstants.CONFIG_KEY_INVOKE_TYPE,
            getInvokeType());
    }

    /**
     * 取得实现业务接口的代理。代理持有调用入口，后续业务方法会另行构造请求和选址。
     *
     * 引用服务
     *
     * @return 服务代理类 t
     * @see com.alipay.sofa.rpc.bootstrap.Bootstraps#from(ConsumerConfig)
     */
    public T refer() {
        if (consumerBootstrap == null) {
            consumerBootstrap = Bootstraps.from(this);
        }
        return consumerBootstrap.refer();
    }

    /**
     * 取消引用服务
     */
    public void unRefer() {
        if (consumerBootstrap != null) {
            consumerBootstrap.unRefer();
        }
    }

    /**
     * 得到服务消费这启动器
     *
     * @return 服务消费这启动器 consumer bootstrap
     */
    public ConsumerBootstrap<T> getConsumerBootstrap() {
        return consumerBootstrap;
    }

    /**
     * 设置编码请求与响应使用的序列化格式。
     *
     * Sets serialization.
     *
     * @param serialization the serialization
     * @return the serialization
     * @see com.alipay.sofa.rpc.config.AbstractInterfaceConfig#setSerialization
     */
    @Override
    public ConsumerConfig<T> setSerialization(String serialization) {
        this.serialization = serialization;
        return this;
    }

    /**
     * 返回服务列表的listener。
     *
     * Gets provider info listener.
     *
     * @return the provider info listener
     */
    public ProviderInfoListener getProviderInfoListener() {
        return providerInfoListener;
    }

    /**
     * 设置服务列表的listener。
     *
     * Sets provider info listener.
     *
     * @param providerInfoListener the provider info listener
     * @return the provider info listener
     */
    public ConsumerConfig<T> setProviderInfoListener(ProviderInfoListener providerInfoListener) {
        this.providerInfoListener = providerInfoListener;
        return this;
    }

    /**
     * 通过{@code sofaStub.invoke} 转交后续调用。
     *
     * @return 文本值
     * @see com.alipay.sofa.rpc.config.AbstractInterfaceConfig#getInterfaceId
     */
    @Override
    public String getInterfaceId() {
        if (StringUtils.equals(RpcConstants.PROTOCOL_TYPE_TRIPLE, this.getProtocol())) {
            Class enclosingClass = this.getProxyClass().getEnclosingClass();
            Method sofaStub = null;
            String serviceName = interfaceId;
            try {
                sofaStub = enclosingClass.getDeclaredMethod("getServiceName");
                serviceName = (String) sofaStub.invoke(null);
            } catch (Throwable e) {
                //ignore
            }
            return serviceName;
        } else {
            return interfaceId;
        }
    }
}
