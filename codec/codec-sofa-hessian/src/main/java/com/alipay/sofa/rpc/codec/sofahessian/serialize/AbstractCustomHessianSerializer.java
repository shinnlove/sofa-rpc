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
package com.alipay.sofa.rpc.codec.sofahessian.serialize;

import com.alipay.sofa.rpc.common.RemotingConstants;
import com.alipay.sofa.rpc.context.RpcInternalContext;
import com.alipay.sofa.rpc.core.exception.RpcErrorType;
import com.alipay.sofa.rpc.core.exception.SofaRpcException;
import com.caucho.hessian.io.SerializerFactory;

/**
 * 组织 Hessian 的定制类型处理，使指定消息可以使用专门的序列化或反序列化实现。
 * 具体处理见{@link #buildSerializeError}。
 * @author <a href=mailto:leizhiyuan@gmail.com>leizhiyuan</a>
 * @author <a href=mailto:zhanggeng.zg@antfin.com>GengZhang</a>
 */
public abstract class AbstractCustomHessianSerializer<T> implements CustomHessianSerializer<T> {

    /**
     * 取得消息序列化实现的工厂。
     *
     * Normal Serializer Factory
     */
    protected SerializerFactory serializerFactory;

    /**
     * Generic Serializer Factory
     */
    protected SerializerFactory genericSerializerFactory;

    /**
     * 构造时保存取得消息序列化实现的工厂。
     *
     * @param serializerFactory 取得消息序列化实现的工厂
     * @param genericSerializerFactory {@code SerializerFactory} 类型的 {@code genericSerializerFactory}
     */
    public AbstractCustomHessianSerializer(SerializerFactory serializerFactory,
                                           SerializerFactory genericSerializerFactory) {
        this.serializerFactory = serializerFactory;
        this.genericSerializerFactory = genericSerializerFactory;
    }

    /**
     * 使用当前消息和异常原因构造编解码阶段的错误。
     *
     * @param message 文本值
     * @return {@code SofaRpcException} 类型的返回结果
     */
    protected SofaRpcException buildDeserializeError(String message) {
        return new SofaRpcException(getErrorCode(false), message);
    }

    /**
     * 使用当前消息和异常原因构造编解码阶段的错误。
     *
     * @param message 文本值
     * @param throwable 导致操作失败的异常
     * @return {@code SofaRpcException} 类型的返回结果
     */
    protected SofaRpcException buildSerializeError(String message, Throwable throwable) {
        return new SofaRpcException(getErrorCode(true), message, throwable);
    }

    /**
     * 使用当前消息和异常原因构造编解码阶段的错误。
     *
     * @param message 文本值
     * @param throwable 导致操作失败的异常
     * @return {@code SofaRpcException} 类型的返回结果
     */
    protected SofaRpcException buildDeserializeError(String message, Throwable throwable) {
        return new SofaRpcException(getErrorCode(false), message, throwable);
    }

    /**
     * 依据客户端或服务端以及编码或解码方向，选取对应的框架错误码。
     * @param serialize true is serialize, false is deserialize.
     * @return 整型值
     */
    private int getErrorCode(boolean serialize) {
        if (RpcInternalContext.getContext().isProviderSide()) {
            return serialize ? RpcErrorType.SERVER_SERIALIZE : RpcErrorType.SERVER_DESERIALIZE;
        } else if (RpcInternalContext.getContext().isConsumerSide()) {
            return serialize ? RpcErrorType.CLIENT_SERIALIZE : RpcErrorType.CLIENT_DESERIALIZE;
        } else {
            return RpcErrorType.UNKNOWN;
        }
    }

    /**
     * 判断消息是否采用泛化调用格式。
     *
     * Is generic request boolean.
     *
     * @param serializeType the serialize type
     * @return the boolean
     */
    protected boolean isGenericRequest(String serializeType) {
        return serializeType != null && !serializeType.equals(RemotingConstants.SERIALIZE_FACTORY_NORMAL);
    }

    /**
     * 判断消息是否采用泛化调用格式。
     *
     * Is generic response boolean.
     *
     * @param serializeType the serialize type
     * @return the boolean
     */
    protected boolean isGenericResponse(String serializeType) {
        return serializeType != null && serializeType.equals(RemotingConstants.SERIALIZE_FACTORY_GENERIC);
    }
}