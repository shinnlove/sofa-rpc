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

import com.alipay.sofa.rpc.transport.AbstractByteBuf;
import io.netty.buffer.ByteBuf;

/**
 * 将 Netty 的缓冲区、通道或批量写操作接入 RPC 传输抽象。 具体处理见{@link #array}、{@link #release}。
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 * @since 5.4.0
 */
public class NettyByteBuffer extends AbstractByteBuf {

    private final ByteBuf byteBuf;

    public NettyByteBuffer(ByteBuf byteBuf) {
        this.byteBuf = byteBuf;
    }

    /**
     * 取得当前实现暴露的字节数组表示。
     *
     * @return 字节数组
     * @see com.alipay.sofa.rpc.transport.AbstractByteBuf#array
     */
    @Override
    public byte[] array() {
        if (byteBuf.hasArray()) {
            // 堆内 ByteBuf
            return byteBuf.array();
        } else {
            // 堆外 ByteBuf
            byte[] bs = new byte[byteBuf.readableBytes()];
            byteBuf.readBytes(bs);
            return bs;
        }
    }

    /**
     * 计算当前读指针到可读区末尾之间的字节数。
     *
     * @return 整型值
     * @see com.alipay.sofa.rpc.transport.AbstractByteBuf#readableBytes
     */
    @Override
    public int readableBytes() {
        return byteBuf.readableBytes();
    }

    /**
     * 委托 {@code byteBuf.refCnt} 处理并返回其结果。
     *
     * @return 判断成立时返回 true
     * @see com.alipay.sofa.rpc.transport.AbstractByteBuf#release
     */
    @Override
    public boolean release() {
        return byteBuf.refCnt() <= 0 || byteBuf.release();
    }
}
