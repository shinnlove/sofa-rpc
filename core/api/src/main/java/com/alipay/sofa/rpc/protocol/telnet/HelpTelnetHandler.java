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
package com.alipay.sofa.rpc.protocol.telnet;

import com.alipay.sofa.rpc.common.utils.StringUtils;
import com.alipay.sofa.rpc.ext.Extension;
import com.alipay.sofa.rpc.protocol.TelnetHandler;
import com.alipay.sofa.rpc.protocol.TelnetHandlerFactory;
import com.alipay.sofa.rpc.transport.AbstractChannel;

import java.util.Map;

/**
 * 处理诊断用的 Telnet 命令，供服务端输出对应命令的结果。 具体处理见{@link #telnet}。
 *
 * @author <a href=mailto:zhanggeng.zg@antfin.com>GengZhang</a>
 */
@Extension("help")
public class HelpTelnetHandler implements TelnetHandler {

    @Override
    public String getCommand() {
        return "help";
    }

    @Override
    public String telnet(AbstractChannel channel, String message) {
        StringBuilder result = new StringBuilder();
        if (StringUtils.isNotBlank(message)) {
            TelnetHandler handler = TelnetHandlerFactory.getHandler(message);
            if (handler != null) {
                result.append(handler.getCommand()).append(LINE)
                    .append(handler.getDescription()).append(LINE);
            } else {
                result.append("Not found command : " + message);
            }
        } else {
            result.append("The supported command include:").append(LINE);
            for (Map.Entry<String, TelnetHandler> entry : TelnetHandlerFactory.getAllHandlers().entrySet()) {
                result.append(entry.getKey()).append(" ");
                //result.append(entry.fetchKey() + "\t : " + entry.getValue().getDescription() + "\r\n");
            }
            result.append(LINE);
        }
        return result.toString();
    }

    /**
     * 返回当前配置或模型的说明。
     *
     * @return 文本值
     * @see com.alipay.sofa.rpc.protocol.TelnetHandler#getDescription
     */
    @Override
    public String getDescription() {
        return "show all support commands!" + LINE + "Usage:\thelp" + LINE + "\thelp [cmd]";
    }

}
