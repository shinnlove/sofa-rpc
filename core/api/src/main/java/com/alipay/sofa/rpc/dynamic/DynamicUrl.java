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
package com.alipay.sofa.rpc.dynamic;

import java.util.Map;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 表示或解析运行期间的配置变更，使监听方能识别变更目标和取值。 具体处理见{@link #parseQueryParams}。
 * @author Narziss
 * @version DynamicUrl.java, v 0.1 2024年10月28日 21:23 Narziss
 */
public class DynamicUrl {

    private final String originalUrl;

    /** 当前使用的通信协议。 */
    private final String protocol;

    /** 服务或连接使用的地址。 */
    private final String address;

    /** 主机名或 IP 地址。 */
    private final String host;

    /** 网络端口。 */
    private final int port;

    /** 资源或服务路径。 */
    private final String path;
    private final Map<String, String> params = new HashMap<>();

    /**
     * 构造时以 {@code configCenterAddress} 初始化 {@code originalUrl}。
     * @param configCenterAddress example: apollo://127.0.0.1:8080/config?appId=xxx&cluster=yyy
     */
    public DynamicUrl(String configCenterAddress) {
        this.originalUrl = configCenterAddress;
        // 正则表达式解析协议、主机、端口、路径和参数，其中路径和参数是可选的
        String regex = "^(\\w+)://([^:/]+):(\\d+)(/[^?]*)?(\\?.*)?$";
        Matcher matcher = Pattern.compile(regex).matcher(configCenterAddress);
        if (matcher.find()) {
            this.protocol = matcher.group(1);
            this.host = matcher.group(2);
            this.port = Integer.parseInt(matcher.group(3));
            // 判断路径是否为空或者为 "/"
            this.path = (matcher.group(4) != null && !matcher.group(4).equals("/")) ? matcher.group(4) : "";
            this.address = this.host + ":" + this.port + this.path;
            if (matcher.group(5) != null) {
                parseQueryParams(matcher.group(5).substring(1));
            }
        } else {
            throw new IllegalArgumentException("Invalid URL format");
        }
    }

    /**
     * 通过{@code params.put} 写入键值映射。
     *
     * @param query 文本值
     */
    private void parseQueryParams(String query) {
        String[] paramPairs = query.split("&");
        for (String paramPair : paramPairs) {
            String[] keyValue = paramPair.split("=", 2);
            if (keyValue.length == 2) {
                params.put(keyValue[0], keyValue[1]);
            }
        }
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    /**
     * 返回当前使用的通信协议。
     *
     * @return 文本值
     */
    public String getProtocol() {
        return protocol;
    }

    /**
     * 返回服务或连接使用的地址。
     *
     * @return 文本值
     */
    public String getAddress() {
        return address;
    }

    /**
     * 返回主机名或 IP 地址。
     *
     * @return 文本值
     */
    public String getHost() {
        return host;
    }

    /**
     * 返回网络端口。
     *
     * @return 整型值
     */
    public int getPort() {
        return port;
    }

    /**
     * 返回资源或服务路径。
     *
     * @return 文本值
     */
    public String getPath() {
        return path;
    }

    public Map<String, String> getParams() {
        return params;
    }

    /**
     * 按 {@code key} 从 {@code params} 取得对应条目。
     *
     * @param key 当前操作所用的键或值
     * @return 文本值
     */
    public String getParam(String key) {
        return params.get(key);
    }
}
