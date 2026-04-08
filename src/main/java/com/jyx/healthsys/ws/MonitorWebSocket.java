package com.jyx.healthsys.ws;

import com.jyx.healthsys.entity.Monitor;
import com.jyx.healthsys.service.MonitorService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
@ServerEndpoint("/ws/monitor")
public class MonitorWebSocket {
    // 静态变量，用来记录当前在线连接数（线程安全）
    private static final CopyOnWriteArraySet<Session> onlineSessions = new CopyOnWriteArraySet<>();

    @OnOpen
    public void onOpen(Session session){
        System.out.println(session.getId());
        
        onlineSessions.add(session);
    }
    @OnClose
    public void onClose(Session session){
        onlineSessions.remove(session);
    }
    //广播给所有客户端
    public static  void broadcast(String msg){
        for(Session session :onlineSessions){
            if(session.isOpen()){
                try {
                    session.getBasicRemote().sendText(msg);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }
}
