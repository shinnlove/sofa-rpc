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
package com.alipay.sofa.rpc.transport.netty;

import com.alipay.sofa.rpc.common.utils.NetUtils;
import com.alipay.sofa.rpc.log.Logger;
import com.alipay.sofa.rpc.log.LoggerFactory;
import com.alipay.sofa.rpc.transport.AbstractChannel;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.FutureListener;

import java.net.InetSocketAddress;

/**
 * 将 Netty 的缓冲区、通道或批量写操作接入 RPC 传输抽象。
 * 具体处理见{@link #writeAndFlush}、{@link #remoteAddress}。
 *
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 * @since 5.4.0
 */
public class NettyChannel extends AbstractChannel<ChannelHandlerContext, Channel> {
    /**
     * slf4j Logger for this class
     */
    private final static Logger   LOGGER = LoggerFactory.getLogger(NettyChannel.class);

    /**
     * 长连接上下文
     */
    private ChannelHandlerContext context;

    /**
     * 通道
     */
    private Channel               channel;

    /** 等待传输通道写出的队列。 */
    private NettyBatchWriteQueue  writeQueue;

    /**
     * 构造时保存承载数据读写的底层通道。
     *
     * @param channel 承载数据读写的底层通道
     */
    public NettyChannel(Channel channel) {
        this.channel = channel;
        this.writeQueue = NettyBatchWriteQueue.createWriteQueue(channel);
    }

    /**
     * 构造时保存长连接上下文。
     *
     * @param context 当前处理器的 Netty 上下文
     */
    public NettyChannel(ChannelHandlerContext context) {
        this.context = context;
        this.channel = context.channel();
    }

    @Override
    public ChannelHandlerContext channelContext() {
        return context;
    }

    /**
     * 返回承载数据读写的底层通道。
     *
     * @return {@code Channel} 类型的返回结果
     * @see com.alipay.sofa.rpc.transport.AbstractChannel#channel
     */
    @Override
    public Channel channel() {
        return channel;
    }

    @Override
    public InetSocketAddress remoteAddress() {
        return (InetSocketAddress) channel.remoteAddress();
    }

    @Override
    public InetSocketAddress localAddress() {
        return (InetSocketAddress) channel.localAddress();
    }

    /**
     * 相关处理见{@link #localAddress}、{@link #remoteAddress}。
     *
     * @param obj {@code Object} 类型的 {@code obj}
     * @see com.alipay.sofa.rpc.transport.AbstractChannel#writeAndFlush
     */
    @Override
    public void writeAndFlush(final Object obj) {
        Future future = writeQueue.enqueue(obj);
        future.addListener((FutureListener) future1 -> {
            if (!future1.isSuccess()) {
                Throwable throwable = future1.cause();
                LOGGER.error("Failed to send to "
                    + NetUtils.channelToString(localAddress(), remoteAddress())
                    + " for msg : " + obj
                    + ", Cause by:", throwable);
            }
        });
    }

    /**
     * 检查本组件当前是否有能力受理或发送调用。
     *
     * @return 判断成立时返回 true
     * @see com.alipay.sofa.rpc.transport.AbstractChannel#isAvailable
     */
    @Override
    public boolean isAvailable() {
        return channel.isOpen() && channel.isActive();
    }

    /**
     * 设置等待传输通道写出的队列。
     *
     * UT only
     * @param writeQueue 等待传输通道写出的队列
     */
    @Deprecated
    public void setWriteQueue(NettyBatchWriteQueue writeQueue) {
        this.writeQueue = writeQueue;
    }

}
