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
package com.alipay.sofa.rpc.registry.mesh.model;

/**
 * 描述 Mesh 控制接口交换的数据，字段与发布、撤销或订阅 API 的请求和响应对应。
 * @author bystander
 * @version $Id: PublishServiceRequest.java, v 0.1 2018年04月03日 11:27 AM bystander Exp $
 */
public class UnPublishServiceResult {

    /** 失败原因的描述。 */
    private String  errorMessage;

    /** 本次操作是否成功。 */
    private boolean success;

    /**
     * 返回失败原因的描述。
     *
     * @return 文本值
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * 设置失败原因的描述。
     *
     * @param errorMessage 失败原因的描述
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /**
     * 返回本次操作是否成功。
     *
     * @return 判断成立时返回 true
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * 设置本次操作是否成功。
     *
     * @param success 本次操作是否成功
     */
    public void setSuccess(boolean success) {
        this.success = success;
    }

    /**
     * 组装当前对象的文本表示，便于在日志与调试器中查看。
     *
     * @return 文本值
     */
    @Override
    public String toString() {
        final StringBuffer sb = new StringBuffer("UnPublishServiceResult{");
        sb.append("errorMessage='").append(errorMessage).append('\'');
        sb.append(", success=").append(success);
        sb.append('}');
        return sb.toString();
    }
}
