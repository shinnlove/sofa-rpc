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
package com.alipay.sofa.rpc.codec.fory.serialize;

import com.alipay.sofa.rpc.codec.CustomSerializer;
import com.alipay.sofa.rpc.common.RemotingConstants;
import com.alipay.sofa.rpc.core.exception.RpcErrorType;
import com.alipay.sofa.rpc.core.exception.SofaRpcException;
import com.alipay.sofa.rpc.core.response.SofaResponse;
import com.alipay.sofa.rpc.transport.AbstractByteBuf;
import com.alipay.sofa.rpc.transport.ByteArrayWrapperByteBuf;
import org.apache.fory.ThreadSafeFory;
import org.apache.fory.memory.MemoryBuffer;

import java.util.Map;

/**
 * 为 SofaResponse 定制序列化逻辑，使业务结果与框架响应信息可以恢复。
 * 具体处理见{@link #decodeObjectByTemplate}、{@link #decodeObject}。
 *
 * Custom serializer for {@link SofaResponse} using Apache Fory.
 *
 * @author <a href="mailto:sunhailin.shl@antgroup.com">sunhailin-Leo</a>
 */
public class SofaResponseForySerializer implements CustomSerializer<SofaResponse> {

    private final ThreadSafeFory fory;

    public SofaResponseForySerializer(ThreadSafeFory fory) {
        this.fory = fory;
    }

    /**
     * 通过{@code fory.serialize} 执行序列化。
     *
     * @param object RPC 响应
     * @param context 键值映射
     * @return {@code AbstractByteBuf} 类型的返回结果
     * @throws SofaRpcException RPC 调用或框架处理失败
     * @see com.alipay.sofa.rpc.codec.CustomSerializer#encodeObject
     */
    @Override
    public AbstractByteBuf encodeObject(SofaResponse object, Map<String, String> context) throws SofaRpcException {
        try {
            MemoryBuffer writeBuffer = MemoryBuffer.newHeapBuffer(32);
            writeBuffer.writerIndex(0);
            fory.serialize(writeBuffer, object);
            return new ByteArrayWrapperByteBuf(writeBuffer.getBytes(0, writeBuffer.writerIndex()));
        } catch (SofaRpcException e) {
            throw e;
        } catch (Exception e) {
            // Fixed: was SERVER_DESERIALIZE, should be SERVER_SERIALIZE for encoding path
            throw new SofaRpcException(RpcErrorType.SERVER_SERIALIZE, e.getMessage(), e);
        }
    }

    /**
     * 通过{@code fory.deserialize} 恢复消息对象。
     *
     * @param data 待处理数据
     * @param context 键值映射
     * @return 携带业务结果或错误信息的 RPC 响应
     * @throws SofaRpcException RPC 调用或框架处理失败
     * @see com.alipay.sofa.rpc.codec.CustomSerializer#decodeObject
     */
    @Override
    public SofaResponse decodeObject(AbstractByteBuf data, Map<String, String> context) throws SofaRpcException {
        MemoryBuffer readBuffer = MemoryBuffer.fromByteArray(data.array());
        try {
            boolean genericSerialize = context != null && isGenericResponse(
                context.get(RemotingConstants.HEAD_GENERIC_TYPE));
            if (genericSerialize) {
                // TODO support generic call
                // Fixed: was CLIENT_SERIALIZE, should be CLIENT_DESERIALIZE for decoding path
                throw new SofaRpcException(RpcErrorType.CLIENT_DESERIALIZE, "Generic call is not supported for now.");
            }
            return (SofaResponse) fory.deserialize(readBuffer);
        } catch (SofaRpcException e) {
            throw e;
        } catch (Exception e) {
            // Fixed: was CLIENT_SERIALIZE, should be CLIENT_DESERIALIZE for decoding path
            throw new SofaRpcException(RpcErrorType.CLIENT_DESERIALIZE, e.getMessage(), e);
        }
    }

    /**
     * 通过{@code fory.deserialize} 恢复消息对象。
     *
     * @param data 待处理数据
     * @param context 键值映射
     * @param template RPC 响应
     * @throws SofaRpcException RPC 调用或框架处理失败
     * @see com.alipay.sofa.rpc.codec.CustomSerializer#decodeObjectByTemplate
     */
    @Override
    public void decodeObjectByTemplate(AbstractByteBuf data, Map<String, String> context, SofaResponse template)
        throws SofaRpcException {
        if (data.readableBytes() <= 0) {
            // Fixed: was CLIENT_SERIALIZE, should be CLIENT_DESERIALIZE for decoding path
            throw new SofaRpcException(RpcErrorType.CLIENT_DESERIALIZE, "Deserialized array is empty.");
        }
        try {
            MemoryBuffer readBuffer = MemoryBuffer.fromByteArray(data.array());
            boolean genericSerialize = context != null && isGenericResponse(
                context.get(RemotingConstants.HEAD_GENERIC_TYPE));
            if (genericSerialize) {
                // TODO support generic call
                throw new SofaRpcException(RpcErrorType.CLIENT_DESERIALIZE, "Generic call is not supported for now.");
            } else {
                SofaResponse tmp = (SofaResponse) fory.deserialize(readBuffer);
                template.setErrorMsg(tmp.getErrorMsg());
                template.setAppResponse(tmp.getAppResponse());
                template.setResponseProps(tmp.getResponseProps());
            }
        } catch (SofaRpcException e) {
            throw e;
        } catch (Exception e) {
            throw new SofaRpcException(RpcErrorType.CLIENT_DESERIALIZE, e.getMessage(), e);
        }
    }

    /**
     * 判断消息是否采用泛化调用格式。
     *
     * @param serializeType 序列化方式的标识
     * @return 判断成立时返回 true
     */
    protected boolean isGenericResponse(String serializeType) {
        return serializeType != null && serializeType.equals(RemotingConstants.SERIALIZE_FACTORY_GENERIC);
    }
}
