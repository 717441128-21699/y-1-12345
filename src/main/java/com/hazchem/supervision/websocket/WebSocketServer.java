package com.hazchem.supervision.websocket;

import cn.hutool.core.util.StrUtil;
import com.hazchem.supervision.util.JwtUtil;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@ServerEndpoint("/ws/notification/{token}")
public class WebSocketServer {

    private static JwtUtil jwtUtil;

    @Autowired
    public void setJwtUtil(JwtUtil jwtUtil) {
        WebSocketServer.jwtUtil = jwtUtil;
    }

    private static final ConcurrentHashMap<Long, WebSocketServer> WEB_SOCKET_MAP = new ConcurrentHashMap<>();

    private Session session;

    private Long userId;

    @OnOpen
    public void onOpen(Session session, @PathParam("token") String token) {
        if (StrUtil.isBlank(token)) {
            log.warn("WebSocket连接失败：token为空");
            try {
                session.close();
            } catch (IOException e) {
                log.error("关闭WebSocket连接失败", e);
            }
            return;
        }

        Long userId = jwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            log.warn("WebSocket连接失败：token无效");
            try {
                session.close();
            } catch (IOException e) {
                log.error("关闭WebSocket连接失败", e);
            }
            return;
        }

        this.session = session;
        this.userId = userId;
        WEB_SOCKET_MAP.put(userId, this);
        log.info("WebSocket连接成功，用户ID：{}，当前在线人数：{}", userId, WEB_SOCKET_MAP.size());
    }

    @OnClose
    public void onClose() {
        if (this.userId != null) {
            WEB_SOCKET_MAP.remove(this.userId);
            log.info("WebSocket连接关闭，用户ID：{}，当前在线人数：{}", userId, WEB_SOCKET_MAP.size());
        }
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        log.debug("收到客户端消息，用户ID：{}，消息：{}", userId, message);
    }

    @OnError
    public void onError(Session session, Throwable error) {
        log.error("WebSocket发生错误，用户ID：{}", userId, error);
    }

    public void sendMessage(String message) {
        try {
            this.session.getBasicRemote().sendText(message);
        } catch (IOException e) {
            log.error("发送WebSocket消息失败，用户ID：{}", userId, e);
        }
    }

    public static void sendMessageToUser(Long userId, String message) {
        WebSocketServer webSocketServer = WEB_SOCKET_MAP.get(userId);
        if (webSocketServer != null) {
            webSocketServer.sendMessage(message);
            log.debug("向用户 {} 发送WebSocket消息：{}", userId, message);
        } else {
            log.debug("用户 {} 不在线，跳过WebSocket推送", userId);
        }
    }

    public static void sendMessageToUsers(Long[] userIds, String message) {
        for (Long userId : userIds) {
            sendMessageToUser(userId, message);
        }
    }

    public static void sendMessageToAll(String message) {
        for (WebSocketServer webSocketServer : WEB_SOCKET_MAP.values()) {
            webSocketServer.sendMessage(message);
        }
        log.debug("向所有在线用户发送WebSocket消息：{}", message);
    }

    public static boolean isUserOnline(Long userId) {
        return WEB_SOCKET_MAP.containsKey(userId);
    }

    public static int getOnlineCount() {
        return WEB_SOCKET_MAP.size();
    }
}
