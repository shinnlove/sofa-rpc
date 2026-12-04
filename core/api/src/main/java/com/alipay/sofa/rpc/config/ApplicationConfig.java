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
package com.alipay.sofa.rpc.config;

import java.io.Serializable;

/**
 * 保存应用级身份和参数；同一应用下的服务配置可以共享这些信息。
 *
 * 应用信息配置
 *
 * @author <a href="mailto:zhanggeng.zg@antfin.com">GengZhang</a>
 */
public class ApplicationConfig implements Serializable {

    /**
     * 应用名称。
     *
     * The App name.
     */
    protected String appName;

    /**
     * 应用标识。
     *
     * The App id.
     */
    protected String appId;

    /**
     * The Ins id.
     */
    protected String insId;

    /**
     * 返回应用名称。
     *
     * Gets app name.
     *
     * @return the app name
     */
    public String getAppName() {
        return appName;
    }

    /**
     * 设置应用名称。
     *
     * Sets app name.
     *
     * @param appName the app name
     * @return the app name
     */
    public ApplicationConfig setAppName(String appName) {
        this.appName = appName;
        return this;
    }

    /**
     * 返回应用标识。
     *
     * Gets app id.
     *
     * @return the app id
     */
    public String getAppId() {
        return appId;
    }

    /**
     * 设置应用标识。
     *
     * Sets app id.
     *
     * @param appId the app id
     * @return the app id
     */
    public ApplicationConfig setAppId(String appId) {
        this.appId = appId;
        return this;
    }

    /**
     * Gets ins id.
     *
     * @return the ins id
     */
    public String getInsId() {
        return insId;
    }

    /**
     * Sets ins id.
     *
     * @param insId the ins id
     * @return the ins id
     */
    public ApplicationConfig setInsId(String insId) {
        this.insId = insId;
        return this;
    }
}
