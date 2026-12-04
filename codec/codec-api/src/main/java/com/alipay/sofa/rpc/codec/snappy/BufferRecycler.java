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
package com.alipay.sofa.rpc.codec.snappy;

import java.lang.ref.SoftReference;

/**
 * 复用压缩与解压所需的临时缓冲，减少重复分配。
 * 实现入口见{@link #instance}、{@link #allocEncodingBuffer}。
 *
 * Simple helper class to encapsulate details of basic buffer
 * recycling scheme, which helps a lot (as per profiling) for
 * smaller encoding cases.
 *
 * @author tatu
 */
class BufferRecycler {
    private final static int                                          MIN_ENCODING_BUFFER = 4000;

    private final static int                                          MIN_OUTPUT_BUFFER   = 8000;

    /**
     * This <code>ThreadLocal</code> contains a {@link SoftReference}
     * to a {@link BufferRecycler} used to provide a low-cost
     * buffer recycling for buffers we need for encoding, decoding.
     */
    final protected static ThreadLocal<SoftReference<BufferRecycler>> recyclerRef         = new ThreadLocal<SoftReference<BufferRecycler>>();

    private byte[]                                                    inputBuffer;
    private byte[]                                                    outputBuffer;

    private byte[]                                                    decodingBuffer;
    private byte[]                                                    encodingBuffer;

    private short[]                                                   encodingHash;

    /**
     * 从线程本地软引用取得回收器，引用已失效时重新创建。
     *
     * Accessor to get thread-local recycler instance
     *
     * @return {@code BufferRecycler} 类型的返回结果
     */
    public static BufferRecycler instance() {
        SoftReference<BufferRecycler> ref = recyclerRef.get();

        BufferRecycler bufferRecycler;
        if (ref == null) {
            bufferRecycler = null;
        } else {
            bufferRecycler = ref.get();
        }

        if (bufferRecycler == null) {
            bufferRecycler = new BufferRecycler();
            recyclerRef.set(new SoftReference<BufferRecycler>(bufferRecycler));
        }
        return bufferRecycler;
    }

    ///////////////////////////////////////////////////////////////////////
    // Buffers for encoding (output)
    ///////////////////////////////////////////////////////////////////////

    /**
     * 取可复用的编码字节数组；容量不足时按请求大小及最小容量重新分配。
     *
     * @param minSize 整型值
     * @return 字节数组
     */
    public byte[] allocEncodingBuffer(int minSize) {
        byte[] buf = encodingBuffer;
        if (buf == null || buf.length < minSize) {
            buf = new byte[Math.max(minSize, MIN_ENCODING_BUFFER)];
        } else {
            encodingBuffer = null;
        }
        return buf;
    }

    /**
     * 归还编码缓冲区，优先保留容量较大的已有或归还数组。
     *
     * @param buffer 当前读写操作使用的缓冲区
     */
    public void releaseEncodeBuffer(byte[] buffer) {
        if (encodingBuffer == null || buffer.length > encodingBuffer.length) {
            encodingBuffer = buffer;
        }
    }

    /**
     * 按输出所需的最小容量取得数组，优先消费本线程回收的缓冲区。
     *
     * @param minSize 整型值
     * @return 字节数组
     */
    public byte[] allocOutputBuffer(int minSize) {
        byte[] buf = outputBuffer;
        if (buf == null || buf.length < minSize) {
            buf = new byte[Math.max(minSize, MIN_OUTPUT_BUFFER)];
        } else {
            outputBuffer = null;
        }
        return buf;
    }

    /**
     * 归还已用的输出数组，供当前线程后续编码重复利用。
     *
     * @param buffer 当前读写操作使用的缓冲区
     */
    public void releaseOutputBuffer(byte[] buffer) {
        if (outputBuffer == null || (buffer != null && buffer.length > outputBuffer.length)) {
            outputBuffer = buffer;
        }
    }

    /**
     * 为压缩时的哈希查询取短整数数组，旧数组太小时按建议容量分配。
     *
     * @param suggestedSize 整型值
     * @return {@code short[]} 类型的返回结果
     */
    public short[] allocEncodingHash(int suggestedSize) {
        short[] buf = encodingHash;
        if (buf == null || buf.length < suggestedSize) {
            buf = new short[suggestedSize];
        } else {
            encodingHash = null;
        }
        return buf;
    }

    /**
     * 回收压缩匹配使用的短整数表，优先保留较大的数组。
     *
     * @param buffer 当前读写操作使用的缓冲区
     */
    public void releaseEncodingHash(short[] buffer) {
        if (encodingHash == null || (buffer != null && buffer.length > encodingHash.length)) {
            encodingHash = buffer;
        }
    }

    ///////////////////////////////////////////////////////////////////////
    // Buffers for decoding (input)
    ///////////////////////////////////////////////////////////////////////

    /**
     * 为输入数据取得足够容量的字节数组，优先使用已归还的大块内存。
     *
     * @param minSize 整型值
     * @return 字节数组
     */
    public byte[] allocInputBuffer(int minSize) {
        byte[] buf = inputBuffer;
        if (buf == null || buf.length < minSize) {
            buf = new byte[Math.max(minSize, MIN_OUTPUT_BUFFER)];
        } else {
            inputBuffer = null;
        }
        return buf;
    }

    /**
     * 把读取完成的输入缓冲区保存在本线程的回收器中。
     *
     * @param buffer 当前读写操作使用的缓冲区
     */
    public void releaseInputBuffer(byte[] buffer) {
        if (inputBuffer == null || (buffer != null && buffer.length > inputBuffer.length)) {
            inputBuffer = buffer;
        }
    }

    /**
     * 取得解码使用的目标数组，复用条件是已缓存缓冲区足够大。
     *
     * @param size 整型值
     * @return 字节数组
     */
    public byte[] allocDecodeBuffer(int size) {
        byte[] buf = decodingBuffer;
        if (buf == null || buf.length < size) {
            buf = new byte[size];
        } else {
            decodingBuffer = null;
        }
        return buf;
    }

    /**
     * 将解码工作区归还回收器，供之后同线程的解码请求使用。
     *
     * @param buffer 当前读写操作使用的缓冲区
     */
    public void releaseDecodeBuffer(byte[] buffer) {
        if (decodingBuffer == null || (buffer != null && buffer.length > decodingBuffer.length)) {
            decodingBuffer = buffer;
        }
    }
}
