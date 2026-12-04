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
package com.alipay.sofa.rpc.common.struct;

import javax.annotation.concurrent.NotThreadSafe;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.util.Arrays;

/**
 * 基于内存字节数组提供流访问，供编解码过程读取或写入。 具体处理见{@link #writeTo}、{@link #close}。
 *
 * 去掉了synchronized关键字，和修改了数组增长策略（ByteArrayOutputStream默认是翻倍）无需关闭
 *
 * @author <a href=mailto:zhanggeng.zg@antfin.com>GengZhang</a>
 */
@NotThreadSafe
public class UnsafeByteArrayOutputStream extends OutputStream {
    protected byte[] mBuffer;

    protected int    mCount;

    /**
     * 使用{@code 32} 调用本类的另一构造入口，沿用相同的初始化流程。
     */
    public UnsafeByteArrayOutputStream() {
        this(32);
    }

    /**
     * 构造时建立 {@code IllegalArgumentException} 实例，作为本组件的初始化步骤。
     *
     * @param size 整型值
     */
    public UnsafeByteArrayOutputStream(int size) {
        if (size < 0) {
            throw new IllegalArgumentException("Negative initial size: " + size);
        }
        mBuffer = new byte[size];
    }

    @Override
    public void write(int b) {
        int newcount = mCount + 1;
        if (newcount > mBuffer.length) {
            mBuffer = Arrays.copyOf(mBuffer, Math.max(mBuffer.length << 1, newcount));
        }
        mBuffer[mCount] = (byte) b;
        mCount = newcount;
    }

    @Override
    public void write(byte[] b, int off, int len) {
        if ((off < 0) || (off > b.length) || (len < 0) || ((off + len) > b.length) || ((off + len) < 0)) {
            throw new IndexOutOfBoundsException();
        }
        if (len == 0) {
            return;
        }
        int newcount = mCount + len;
        if (newcount > mBuffer.length) {
            mBuffer = Arrays.copyOf(mBuffer, Math.max(mBuffer.length << 1, newcount));
        }
        System.arraycopy(b, off, mBuffer, mCount, len);
        mCount = newcount;
    }

    /**
     * 返回当前集合所含元素的数量。
     *
     * @return 整型值
     */
    public int size() {
        return mCount;
    }

    public void reset() {
        mCount = 0;
    }

    public byte[] toByteArray() {
        return Arrays.copyOf(mBuffer, mCount);
    }

    public ByteBuffer toByteBuffer() {
        return ByteBuffer.wrap(mBuffer, 0, mCount);
    }

    /**
     * 委托 {@code out.write} 处理。
     *
     * @param out 输出目标
     * @throws IOException 读写底层资源失败
     */
    public void writeTo(OutputStream out) throws IOException {
        out.write(mBuffer, 0, mCount);
    }

    @Override
    public String toString() {
        return new String(mBuffer, 0, mCount);
    }

    public String toString(String charset) throws UnsupportedEncodingException {
        return new String(mBuffer, 0, mCount, charset);
    }

    /**
     * 该实现保留此回调入口，调用后直接返回。
     *
     * @throws IOException 读写底层资源失败
     */
    @Override
    public void close() throws IOException {
    }
}