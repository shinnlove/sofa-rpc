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

import com.alipay.sofa.rpc.common.utils.StringUtils;
import com.alipay.sofa.rpc.log.Logger;
import com.alipay.sofa.rpc.log.LoggerFactory;

import java.util.EventObject;
import java.util.HashMap;
import java.util.Map;

/**
 * 表示或解析运行期间的配置变更，使监听方能识别变更目标和取值。 具体处理见{@link #parseConfigurationLines}。
 * @author Narziss
 * @version ConfigChangedEvent.java, v 0.1 2024年09月15日 20:12 Narziss
 */

public class ConfigChangedEvent extends EventObject {

    private final static Logger LOGGER = LoggerFactory.getLogger(ConfigChangedEvent.class);

    /** 当前操作所用的键或值。 */
    private final String key;

    /** 消息正文。 */
    private final String content;

    /** 通知所描述的变更类型。 */
    private final ConfigChangeType changeType;

    /** 接收到的动态配置键值表。 */
    private final Map<String, String> dynamicValueMap = new HashMap<>();

    /**
     * 使用{@code key, content, ConfigChangeType.MODIFIED} 调用本类的另一构造入口，沿用相同的初始化流程。
     *
     * @param key 当前操作所用的键或值
     * @param content 消息正文
     */
    public ConfigChangedEvent(String key, String content) {
        this(key, content, ConfigChangeType.MODIFIED);
    }

    /**
     * 构造时保存当前操作所用的键或值和消息正文。
     *
     * @param key 当前操作所用的键或值
     * @param content 消息正文
     * @param changeType 通知所描述的变更类型
     */
    public ConfigChangedEvent(String key, String content, ConfigChangeType changeType) {
        super(key);
        this.key = key;
        this.content = content;
        this.changeType = changeType;
        if (StringUtils.isNotBlank(content)) {
            parseConfigurationLines(content);
        }
    }

    /**
     * 通过{@code dynamicValueMap.put} 写入键值映射。
     *
     * @param content 消息正文
     */
    private void parseConfigurationLines(String content) {
        String[] lines = content.split(System.lineSeparator());
        for (String line : lines) {
            String[] keyValue = line.split("=", 2);
            if (keyValue.length == 2) {
                String mapKey = keyValue[0].trim();
                String mapValue = keyValue[1].trim();
                dynamicValueMap.put(mapKey, mapValue);
            } else {
                LOGGER.warn("Malformed configuration line: {}", line);
            }
        }
    }

    /**
     * 返回当前操作所用的键或值。
     *
     * @return 文本值
     */
    public String getKey() {
        return key;
    }

    /**
     * 返回消息正文。
     *
     * @return 文本值
     */
    public String getContent() {
        return content;
    }

    /**
     * 返回通知所描述的变更类型。
     *
     * @return {@code ConfigChangeType} 类型的返回结果
     */
    public ConfigChangeType getChangeType() {
        return changeType;
    }

    /**
     * 返回接收到的动态配置键值表。
     *
     * @return 键值映射
     */
    public Map<String, String> getDynamicValueMap() {
        return dynamicValueMap;
    }

}
