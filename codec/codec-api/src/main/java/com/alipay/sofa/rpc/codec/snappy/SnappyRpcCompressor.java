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

import com.alipay.sofa.rpc.codec.Compressor;
import com.alipay.sofa.rpc.ext.Extension;
import com.alipay.sofa.rpc.log.Logger;
import com.alipay.sofa.rpc.log.LoggerFactory;

import java.util.Arrays;

/**
 * 为 RPC 负载实现本类命名的压缩格式，发送端压缩与接收端解压必须配对。
 * 具体处理见{@link #maxCompressedLength}、{@link #deCompress}。
 *
 * SnappyRpcCompressor
 *
 * @author <a href=mailto:zhanggeng.zg@antfin.com>GengZhang</a>
 */
@Extension(value = "snappy", code = 2)
public final class SnappyRpcCompressor implements Compressor {

    /**
     * slf4j Logger for this class
     */
    private final static Logger LOGGER = LoggerFactory.getLogger(SnappyRpcCompressor.class);

    public SnappyRpcCompressor() {
        if (LOGGER.isInfoEnabled()) {
            LOGGER.info("Init Snappy compressor");
        }
    }

    /**
     * 按当前格式还原压缩数据，供上层消息解码继续处理。
     *
     * @param src 字节数组
     * @return 字节数组
     * @see com.alipay.sofa.rpc.codec.Compressor#deCompress
     */
    @Override
    public byte[] deCompress(byte[] src) {
        return uncompress(src, 0, src.length);
    }

    /**
     * 委托 {@code SnappyDecompressor.getUncompressedLength} 处理并返回其结果。
     *
     * @param compressed 字节数组
     * @param compressedOffset 整型值
     * @return 整型值
     * @throws CorruptionException 执行该操作时向调用方传播的异常
     */
    public int getUncompressedLength(byte[] compressed, int compressedOffset)
        throws CorruptionException {
        return SnappyDecompressor.getUncompressedLength(compressed, compressedOffset);
    }

    /**
     * 按当前格式还原压缩数据，供上层消息解码继续处理。
     *
     * @param compressed 字节数组
     * @param compressedOffset 整型值
     * @param compressedSize 整型值
     * @return 字节数组
     * @throws CorruptionException 执行该操作时向调用方传播的异常
     */
    public byte[] uncompress(byte[] compressed, int compressedOffset, int compressedSize)
        throws CorruptionException {
        return SnappyDecompressor.uncompress(compressed, compressedOffset, compressedSize);
    }

    /**
     * 按当前格式还原压缩数据，供上层消息解码继续处理。
     *
     * @param compressed 字节数组
     * @param compressedOffset 整型值
     * @param compressedSize 整型值
     * @param uncompressed 字节数组
     * @param uncompressedOffset 整型值
     * @return 整型值
     * @throws CorruptionException 执行该操作时向调用方传播的异常
     */
    public int uncompress(byte[] compressed, int compressedOffset, int compressedSize, byte[] uncompressed,
                          int uncompressedOffset)
        throws CorruptionException {
        return SnappyDecompressor.uncompress(compressed, compressedOffset, compressedSize, uncompressed,
            uncompressedOffset);
    }

    /**
     * 委托 {@code SnappyCompressor.maxCompressedLength} 处理并返回其结果。
     *
     * @param sourceLength 整型值
     * @return 整型值
     */
    public int maxCompressedLength(int sourceLength) {
        return SnappyCompressor.maxCompressedLength(sourceLength);
    }

    /**
     * 将输入负载按当前算法压缩，返回或写入编码后的数据。
     *
     * @param uncompressed 字节数组
     * @param uncompressedOffset 整型值
     * @param uncompressedLength 整型值
     * @param compressed 字节数组
     * @param compressedOffset 整型值
     * @return 整型值
     */
    public int compress(
                        byte[] uncompressed,
                        int uncompressedOffset,
                        int uncompressedLength,
                        byte[] compressed,
                        int compressedOffset) {
        return SnappyCompressor.compress(uncompressed,
            uncompressedOffset,
            uncompressedLength,
            compressed,
            compressedOffset);
    }

    /**
     * 将输入负载按当前算法压缩，返回或写入编码后的数据。
     *
     * @param data 待处理数据
     * @return 字节数组
     * @see com.alipay.sofa.rpc.codec.Compressor#compress
     */
    @Override
    public byte[] compress(byte[] data) {
        byte[] compressedOut = new byte[maxCompressedLength(data.length)];
        int compressedSize = compress(data, 0, data.length, compressedOut, 0);
        byte[] trimmedBuffer = Arrays.copyOf(compressedOut, compressedSize);
        return trimmedBuffer;
    }

    static final int LITERAL            = 0;
    static final int COPY_1_BYTE_OFFSET = 1; // 3 bit length + 3 bits of offset in opcode
    static final int COPY_2_BYTE_OFFSET = 2;
    static final int COPY_4_BYTE_OFFSET = 3;
}
