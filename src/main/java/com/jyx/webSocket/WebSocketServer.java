package com.jyx.webSocket;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.springframework.stereotype.Component;
import springfox.documentation.spring.web.json.Json;

import javax.websocket.OnClose;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * WebSocket服务
 */
@Component
@ServerEndpoint("/ws/{sid}")
public class WebSocketServer {

    //存放会话对象
    private static Map<String, Session> sessionMap = new HashMap();

    /**
     * 连接建立成功调用的方法
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("sid") String sid) {
        System.out.println("客户端：" + sid + "建立连接");
        sessionMap.put(sid, session);
    }

    /**
     * 收到客户端消息后调用的方法
     *
     * @param message 客户端发送过来的消息
     */
    private void broadcastMessage(String message, String senderId) {
        sessionMap.forEach((id, session) -> {
            if (!id.equals(senderId)) {
                try {
                    session.getBasicRemote().sendText(message);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    @OnMessage
    public void onMessage(String message, @PathParam("sid") String sid) {
        System.out.println("收到来自客户端：" + sid + "的信息:" + message);
        try {
            // 解析JSON消息
            JSONObject jsonObject = JSON.parseObject(message);
            Integer targetId = jsonObject.getInteger("target");
            String content = jsonObject.getString("content");

            // 构建返回消息（可以包含发送者信息）
//            JSONObject response = new JSONObject();
//            response.put("target", sid);
//            response.put("content", content);
//            response.put("timestamp", System.currentTimeMillis());

            sessionMap.forEach((id, session) -> {
                if (session.isOpen()) { // 可选判断是否开启
                    // 检查是否是目标会话
                    String sessionId = (String) session.getUserProperties().get("sid");
                    if (sessionId != null && sessionId.equals(targetId.toString())) {
                        try {
                            session.getBasicRemote().sendText(jsonObject.toJSONString());
                            System.out.println("已发送消息给客户端：" + targetId);
                        } catch (IOException e) {
                            e.printStackTrace();
                            System.out.println("发送消息给客户端" + targetId + "失败");
                        }
                    }
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("处理消息时发生错误：" + e.getMessage());
        }
    }
    /**
     * 连接关闭调用的方法
     *
     * @param sid
     */
    @OnClose
    public void onClose(@PathParam("sid") String sid) {
        System.out.println("连接断开:" + sid);
        sessionMap.remove(sid);
    }

    /**
     * 群发
     *
     * @param message
     */
    public void sendToAllClient(String message) {
        Collection<Session> sessions = sessionMap.values();
        for (Session session : sessions) {
            try {
                //服务器向客户端发送消息
                session.getBasicRemote().sendText(message);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    private void broadcastMessage(String message) {
        sessionMap.forEach((id, session) -> {
            try {
                session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }
}
