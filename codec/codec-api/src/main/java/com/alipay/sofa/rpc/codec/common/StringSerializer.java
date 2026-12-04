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
package com.alipay.sofa.rpc.codec.common;

import com.alipay.sofa.rpc.common.RpcConstants;

/**
 * 负责字符串与字节形式的转换，注册中心等组件也复用它处理文本。
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 * @since 5.4.0
 */
public final class StringSerializer {

    /**
     * 按当前实现的输出格式写入编码数据。
     *
     * @param s 文本值
     * @return 字节数组
     */
    public static byte[] encode(String s) {
        return s == null ? new byte[0] : s.getBytes(RpcConstants.DEFAULT_CHARSET);
    }

    /**
     * 按照本解码器负责的格式读取输入，交付解码后的结果。
     *
     * @param data 待处理数据
     * @return 文本值
     */
    public static String decode(byte[] data) {
        return data == null ? null : new String(data, RpcConstants.DEFAULT_CHARSET);
    }
}
