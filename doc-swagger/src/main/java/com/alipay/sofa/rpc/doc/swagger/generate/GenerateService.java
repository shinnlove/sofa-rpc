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
package com.alipay.sofa.rpc.doc.swagger.generate;

import com.alipay.sofa.rpc.bootstrap.ProviderBootstrap;
import com.alipay.sofa.rpc.config.ProviderConfig;
import com.alipay.sofa.rpc.config.ServerConfig;
import com.alipay.sofa.rpc.context.RpcRuntimeContext;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.swagger.models.Info;
import io.swagger.models.Swagger;
import io.swagger.util.Json;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 从公开的服务与方法描述里提取 API 文档所需信息，供 Swagger 模块展示。
 * @author <a href=mailto:orezsilence@163.com>zhangchengxi</a>
 */
public class GenerateService {

    private String defaultProtocol = "bolt";
    private String basePath        = "/rest/";

    public GenerateService() {
    }

    /**
     * 将 {@code defaultProtocol}、{@code basePath} 保存在本实例中，供后续操作复用。
     *
     * @param defaultProtocol 文本值
     * @param basePath 文本值
     */
    public GenerateService(String defaultProtocol, String basePath) {
        this.defaultProtocol = defaultProtocol;
        this.basePath = basePath;
    }

    public String generate() {
        return generate(defaultProtocol);
    }

    /**
     * 通过{@code interfaceMapRef.put} 写入键值映射。
     *
     * @param protocol 当前使用的通信协议
     * @return 文本值
     */
    public String generate(String protocol) {
        if (protocol == null) {
            protocol = defaultProtocol;
        }
        Swagger swagger = new Swagger();

        swagger.setInfo(getInfo());
        swagger.setBasePath(basePath);

        Map<Class<?>, Object> interfaceMapRef = new HashMap<>();
        List<ProviderBootstrap> providerBootstraps = RpcRuntimeContext.getProviderConfigs();
        for (ProviderBootstrap providerBootstrap : providerBootstraps) {
            ProviderConfig providerConfig = providerBootstrap.getProviderConfig();
            List<ServerConfig> server = providerConfig.getServer();
            for (ServerConfig serverConfig : server) {
                if (serverConfig.getProtocol().equals(protocol)) {
                    interfaceMapRef.put(providerConfig.getProxyClass(), providerConfig.getRef());
                    break;
                }
            }
        }

        Reader.read(swagger, interfaceMapRef, "");
        String result = null;
        try {
            result = Json.mapper().writeValueAsString(swagger);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 向 {@code info} 写入版本标识、{@code title}。
     *
     * @return {@code Info} 类型的返回结果
     */
    public Info getInfo() {
        Info info = new Info();
        info.setVersion("");
        info.setTitle("Swagger API");
        return info;
    }
}
