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
package com.alipay.sofa.gen.domain;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 保存生成器渲染服务或方法模板时使用的描述信息。
 * 具体处理见{@link #serverStreamingMethods}、{@link #unaryMethods}。
 *
 * Template class for proto Service objects.
 */
public class ServiceContext {
    private String              fileName;
    private String              protoName;
    private String              packageName;

    /** 类型名称。 */
    private String              className;

    /** 供服务索引使用的名称。 */
    private String              serviceName;

    /** 当前声明是否已标记为过时。 */
    private boolean             deprecated;
    private String              javaDoc;
    private List<MethodContext> methods     = new ArrayList<>();
    private  Set<String>         methodTypes = new HashSet<>();

    /**
     * 通过{@code list.add} 追加元素。
     *
     * @return 列表
     */
    public List<MethodContext> unaryRequestMethods() {
        List<MethodContext> list = new ArrayList<>();
        for (MethodContext m : methods) {
            if (!m.isManyInput()) {
                list.add(m);
            }
        }
        return list;
    }

    /**
     * 通过{@code list.add} 追加元素。
     *
     * @return 列表
     */
    public List<MethodContext> unaryMethods() {
        List<MethodContext> list = new ArrayList<>();
        for (MethodContext m : methods) {
            if ((!m.isManyInput() && !m.isManyOutput())) {
                list.add(m);
            }
        }
        return list;
    }

    /**
     * 通过{@code list.add} 追加元素。
     *
     * @return 列表
     */
    public List<MethodContext> serverStreamingMethods() {
        List<MethodContext> list = new ArrayList<>();
        for (MethodContext m : methods) {
            if (!m.isManyInput() && m.isManyOutput()) {
                list.add(m);
            }
        }
        return list;
    }

    /**
     * 通过{@code list.add} 追加元素。
     *
     * @return 列表
     */
    public List<MethodContext> biStreamingMethods() {
        List<MethodContext> list = new ArrayList<>();
        for (MethodContext m : methods) {
            if (m.isManyInput()) {
                list.add(m);
            }
        }
        return list;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getProtoName() {
        return protoName;
    }

    public void setProtoName(String protoName) {
        this.protoName = protoName;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    /**
     * 返回类型名称。
     *
     * @return 文本值
     */
    public String getClassName() {
        return className;
    }

    /**
     * 设置类型名称。
     *
     * @param className 类型名称
     */
    public void setClassName(String className) {
        this.className = className;
    }

    /**
     * 返回供服务索引使用的名称。
     *
     * @return 文本值
     */
    public String getServiceName() {
        return serviceName;
    }

    /**
     * 设置供服务索引使用的名称。
     *
     * @param serviceName 供服务索引使用的名称
     */
    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    /**
     * 返回当前声明是否已标记为过时。
     *
     * @return 判断成立时返回 true
     */
    public boolean isDeprecated() {
        return deprecated;
    }

    /**
     * 设置当前声明是否已标记为过时。
     *
     * @param deprecated 当前声明是否已标记为过时
     */
    public void setDeprecated(boolean deprecated) {
        this.deprecated = deprecated;
    }

    public String getJavaDoc() {
        return javaDoc;
    }

    public void setJavaDoc(String javaDoc) {
        this.javaDoc = javaDoc;
    }

    public List<MethodContext> getMethods() {
        return methods;
    }

    public void setMethods(List<MethodContext> methods) {
        this.methods = methods;
    }

    public Set<String> getMethodTypes() {
        return methodTypes;
    }

    public void setMethodTypes(Set<String> methodTypes) {
        this.methodTypes = methodTypes;
    }
}