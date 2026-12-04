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
 * 为 Snappy 编解码提供对底层字节存储的访问和复制操作。
 * 具体处理见{@link #badPositionIndex}、{@link #badPositionIndexes}。
 */
final class SnappyInternalUtils {
    private SnappyInternalUtils() {
    }

    private static final Memory memory;

    static {
        // Try to only load one implementation of Memory to assure the call sites are monomorphic (fast)
        Memory memoryInstance = null;
        try {
            Class<? extends Memory> unsafeMemoryClass = SnappyInternalUtils.class.getClassLoader()
                .loadClass("org.iq80.snappy.UnsafeMemory").asSubclass(Memory.class);
            Memory unsafeMemory = unsafeMemoryClass.newInstance();
            if (unsafeMemory.loadInt(new byte[4], 0) == 0) {
                memoryInstance = unsafeMemory;
            }
        } catch (Throwable ignored) { // NOPMD
        }
        if (memoryInstance == null) {
            try {
                Class<? extends Memory> slowMemoryClass = SnappyInternalUtils.class.getClassLoader()
                    .loadClass("com.alipay.sofa.rpc.codec.snappy.SlowMemory").asSubclass(Memory.class);
                Memory slowMemory = slowMemoryClass.newInstance();
                if (slowMemory.loadInt(new byte[4], 0) == 0) {
                    memoryInstance = slowMemory;
                } else {
                    throw new AssertionError("SlowMemory class is broken!");
                }
            } catch (Throwable ignored) {
                throw new AssertionError("Could not find SlowMemory class");
            }
        }
        memory = memoryInstance;
    }

    static final boolean        HAS_UNSAFE = memory.fastAccessSupported();

    /**
     * 将处理交给{@link #checkPositionIndexes}。
     *
     * @param left 字节数组
     * @param leftIndex 整型值
     * @param right 字节数组
     * @param rightIndex 整型值
     * @param length 整型值
     * @return 判断成立时返回 true
     */
    static boolean equals(byte[] left, int leftIndex, byte[] right, int rightIndex, int length) {
        checkPositionIndexes(leftIndex, leftIndex + length, left.length);
        checkPositionIndexes(rightIndex, rightIndex + length, right.length);

        for (int i = 0; i < length; i++) {
            if (left[leftIndex + i] != right[rightIndex + i]) {
                return false;
            }
        }
        return true;
    }

    /**
     * 从给定位置读取当前压缩算法所需的数据。
     *
     * @param data 待处理数据
     * @param index 整型值
     * @return 整型值
     */
    public static int lookupShort(short[] data, int index) {
        return memory.lookupShort(data, index);
    }

    /**
     * 从给定位置读取当前压缩算法所需的数据。
     *
     * @param data 待处理数据
     * @param index 整型值
     * @return 整型值
     */
    public static int loadByte(byte[] data, int index) {
        return memory.loadByte(data, index);
    }

    /**
     * 从给定位置读取当前压缩算法所需的数据。
     *
     * @param data 待处理数据
     * @param index 整型值
     * @return 整型值
     */
    static int loadInt(byte[] data, int index) {
        return memory.loadInt(data, index);
    }

    /**
     * 从指定起点复制当前算法需要的字节段。
     *
     * @param src 字节数组
     * @param srcIndex 整型值
     * @param dest 字节数组
     * @param destIndex 整型值
     */
    static void copyLong(byte[] src, int srcIndex, byte[] dest, int destIndex) {
        memory.copyLong(src, srcIndex, dest, destIndex);
    }

    /**
     * 从给定位置读取当前压缩算法所需的数据。
     *
     * @param data 待处理数据
     * @param index 整型值
     * @return 长整型值
     */
    static long loadLong(byte[] data, int index) {
        return memory.loadLong(data, index);
    }

    /**
     * 从指定起点复制当前算法需要的字节段。
     *
     * @param input 字节数组
     * @param inputIndex 整型值
     * @param output 字节数组
     * @param outputIndex 整型值
     * @param length 整型值
     */
    static void copyMemory(byte[] input, int inputIndex, byte[] output, int outputIndex, int length) {
        memory.copyMemory(input, inputIndex, output, outputIndex, length);
    }

    //
    // Copied from Guava Preconditions
    static <T> T checkNotNull(T reference, String errorMessageTemplate, Object... errorMessageArgs) {
        if (reference == null) {
            // If either of these parameters is null, the right thing happens anyway
            throw new NullPointerException(String.format(errorMessageTemplate, errorMessageArgs));
        }
        return reference;
    }

    static void checkArgument(boolean expression, String errorMessageTemplate, Object... errorMessageArgs) {
        if (!expression) {
            throw new IllegalArgumentException(String.format(errorMessageTemplate, errorMessageArgs));
        }
    }

    /**
     * 将处理交给{@link #badPositionIndexes}。
     *
     * @param start 整型值
     * @param end 整型值
     * @param size 整型值
     */
    static void checkPositionIndexes(int start, int end, int size) {
        // Carefully optimized for execution by hotspot (explanatory comment above)
        if (start < 0 || end < start || end > size) {
            throw new IndexOutOfBoundsException(badPositionIndexes(start, end, size));
        }
    }

    /**
     * 将处理交给{@link #badPositionIndex}。
     *
     * @param start 整型值
     * @param end 整型值
     * @param size 整型值
     * @return 文本值
     */
    static String badPositionIndexes(int start, int end, int size) {
        if (start < 0 || start > size) {
            return badPositionIndex(start, size, "start index");
        }
        if (end < 0 || end > size) {
            return badPositionIndex(end, size, "end index");
        }
        // end < start
        return String.format("end index (%s) must not be less than start index (%s)", end, start);
    }

    static String badPositionIndex(int index, int size, String desc) {
        if (index < 0) {
            return String.format("%s (%s) must not be negative", desc, index);
        } else if (size < 0) {
            throw new IllegalArgumentException("negative size: " + size);
        } else { // index > size
            return String.format("%s (%s) must not be greater than size (%s)", desc, index, size);
        }
    }
}
