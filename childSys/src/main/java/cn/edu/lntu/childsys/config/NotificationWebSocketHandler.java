package cn.edu.lntu.childsys.config;

import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * 通知WebSocket处理器
 */
@Slf4j
public class NotificationWebSocketHandler extends TextWebSocketHandler {
    
    // 存储所有连接的会话
    private static final Set<WebSocketSession> sessions = new CopyOnWriteArraySet<>();
    
    // 存储用户ID与会话的映射
    private static final Map<Long, WebSocketSession> userSessions = new ConcurrentHashMap<>();
    
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.add(session);
        log.info("WebSocket连接建立，当前连接数：{}", sessions.size());
        
        // 尝试从URL参数中获取用户ID
        Long userId = getUserIdFromSession(session);
        if (userId != null) {
            userSessions.put(userId, session);
            log.info("用户 {} 已连接WebSocket", userId);
        }
    }
    
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        log.debug("收到WebSocket消息：{}", payload);
        
        // 处理心跳消息
        if ("ping".equals(payload)) {
            session.sendMessage(new TextMessage("pong"));
        }
    }
    
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session);
        
        // 从用户会话映射中移除
        Long userId = getUserIdFromSession(session);
        if (userId != null) {
            userSessions.remove(userId);
        }
        
        log.info("WebSocket连接关闭，当前连接数：{}", sessions.size());
    }
    
    /**
     * 发送消息给指定用户
     */
    public static void sendToUser(Long userId, Object message) {
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new TextMessage(JSON.toJSONString(message)));
                log.debug("发送消息给用户 {}: {}", userId, message);
            } catch (IOException e) {
                log.error("发送WebSocket消息失败，用户ID：{}", userId, e);
            }
        }
    }
    
    /**
     * 广播消息给所有连接
     */
    public static void broadcast(Object message) {
        String jsonMessage = JSON.toJSONString(message);
        for (WebSocketSession session : sessions) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(new TextMessage(jsonMessage));
                } catch (IOException e) {
                    log.error("广播WebSocket消息失败", e);
                }
            }
        }
        log.debug("广播消息给 {} 个连接", sessions.size());
    }
    
    /**
     * 从会话中获取用户ID
     */
    private Long getUserIdFromSession(WebSocketSession session) {
        try {
            String query = session.getUri().getQuery();
            if (query != null && query.contains("userId=")) {
                String userIdStr = query.substring(query.indexOf("userId=") + 7);
                if (userIdStr.contains("&")) {
                    userIdStr = userIdStr.substring(0, userIdStr.indexOf("&"));
                }
                return Long.valueOf(userIdStr);
            }
        } catch (Exception e) {
            log.warn("从WebSocket会话中获取用户ID失败");
        }
        return null;
    }
}
