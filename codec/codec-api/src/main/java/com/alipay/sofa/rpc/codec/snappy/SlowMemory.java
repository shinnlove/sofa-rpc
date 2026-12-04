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

/**
 * 为 Snappy 编解码提供对底层字节存储的访问和复制操作。 具体处理见{@link #loadLong}、{@link #loadInt}。
 */
class SlowMemory implements Memory {
    /**
     * 判断当前内存访问实现能否采用快速访问路径。
     *
     * @return 判断成立时返回 true
     * @see com.alipay.sofa.rpc.codec.snappy.Memory#fastAccessSupported
     */
    @Override
    public boolean fastAccessSupported() {
        return false;
    }

    /**
     * 从给定位置读取当前压缩算法所需的数据。
     *
     * @param data 待处理数据
     * @param index 整型值
     * @return 整型值
     * @see com.alipay.sofa.rpc.codec.snappy.Memory#lookupShort
     */
    @Override
    public int lookupShort(short[] data, int index) {
        return data[index] & 0xFFFF;
    }

    /**
     * 从给定位置读取当前压缩算法所需的数据。
     *
     * @param data 待处理数据
     * @param index 整型值
     * @return 整型值
     * @see com.alipay.sofa.rpc.codec.snappy.Memory#loadByte
     */
    @Override
    public int loadByte(byte[] data, int index) {
        return data[index] & 0xFF;
    }

    /**
     * 从给定位置读取当前压缩算法所需的数据。
     *
     * @param data 待处理数据
     * @param index 整型值
     * @return 整型值
     * @see com.alipay.sofa.rpc.codec.snappy.Memory#loadInt
     */
    @Override
    public int loadInt(byte[] data, int index) {
        return (data[index] & 0xff) |
            (data[index + 1] & 0xff) << 8 |
            (data[index + 2] & 0xff) << 16 |
            (data[index + 3] & 0xff) << 24;
    }

    /**
     * 从指定起点复制当前算法需要的字节段。
     *
     * @param src 字节数组
     * @param srcIndex 整型值
     * @param dest 字节数组
     * @param destIndex 整型值
     * @see com.alipay.sofa.rpc.codec.snappy.Memory#copyLong
     */
    @Override
    public void copyLong(byte[] src, int srcIndex, byte[] dest, int destIndex) {
        for (int i = 0; i < 8; i++) {
            dest[destIndex + i] = src[srcIndex + i];
        }
    }

    /**
     * 从给定位置读取当前压缩算法所需的数据。
     *
     * @param data 待处理数据
     * @param index 整型值
     * @return 长整型值
     * @see com.alipay.sofa.rpc.codec.snappy.Memory#loadLong
     */
    @Override
    public long loadLong(byte[] data, int index) {
        return (data[index] & 0xffL) |
            (data[index + 1] & 0xffL) << 8 |
            (data[index + 2] & 0xffL) << 16 |
            (data[index + 3] & 0xffL) << 24 |
            (data[index + 4] & 0xffL) << 32 |
            (data[index + 5] & 0xffL) << 40 |
            (data[index + 6] & 0xffL) << 48 |
            (data[index + 7] & 0xffL) << 56;
    }

    /**
     * 从指定起点复制当前算法需要的字节段。
     *
     * @param input 字节数组
     * @param inputIndex 整型值
     * @param output 字节数组
     * @param outputIndex 整型值
     * @param length 整型值
     * @see com.alipay.sofa.rpc.codec.snappy.Memory#copyMemory
     */
    @Override
    public void copyMemory(byte[] input, int inputIndex, byte[] output, int outputIndex, int length) {
        System.arraycopy(input, inputIndex, output, outputIndex, length);
    }
}
