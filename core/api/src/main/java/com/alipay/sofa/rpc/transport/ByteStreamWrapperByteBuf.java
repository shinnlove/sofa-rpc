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

import com.alipay.sofa.rpc.common.struct.UnsafeByteArrayOutputStream;

/**
 * 为消息编解码提供缓冲区视图，以字节数组或流承载协议数据。 具体处理见{@link #array}、{@link #readableBytes}。
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 */
public class ByteStreamWrapperByteBuf extends AbstractByteBuf {

    private final UnsafeByteArrayOutputStream data;

    public ByteStreamWrapperByteBuf(UnsafeByteArrayOutputStream data) {
        this.data = data;
    }

    /**
     * 取得当前实现暴露的字节数组表示。
     *
     * @return 字节数组
     * @see com.alipay.sofa.rpc.transport.AbstractByteBuf#array
     */
    @Override
    public byte[] array() {
        return data == null ? null : data.toByteArray();
    }

    /**
     * 计算当前读指针到可读区末尾之间的字节数。
     *
     * @return 整型值
     * @see com.alipay.sofa.rpc.transport.AbstractByteBuf#readableBytes
     */
    @Override
    public int readableBytes() {
        return data == null ? 0 : data.size();
    }

    @Override
    public boolean release() {
        return true;
    }
}
