package com.cumt.foodreview.websocket;

import com.cumt.foodreview.dto.CommentVO;
import com.cumt.foodreview.dto.PostVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotifyWebSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper;
    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);
        send(session, Map.of("type", "ONLINE_COUNT", "data", sessions.size()));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        if ("ping".equalsIgnoreCase(message.getPayload())) {
            send(session, Map.of("type", "PONG", "data", System.currentTimeMillis()));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);
        broadcast(Map.of("type", "ONLINE_COUNT", "data", sessions.size()));
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.debug("WebSocket transport error: {}", exception.getMessage());
        sessions.remove(session);
    }

    public void broadcastNewComment(CommentVO comment) {
        broadcast(Map.of("type", "NEW_COMMENT", "pid", comment.getPid(), "data", comment));
    }

    public void broadcastNewPost(PostVO post) {
        broadcast(Map.of("type", "NEW_POST", "pid", post.getPid(), "data", post));
    }

    public void broadcastCommentDeleted(Long pid, Long cid) {
        broadcast(Map.of("type", "COMMENT_DELETED", "pid", pid, "cid", cid));
    }

    private void broadcast(Object payload) {
        String json;
        try {
            json = objectMapper.writeValueAsString(payload);
        } catch (Exception ex) {
            log.warn("Failed to serialize websocket payload", ex);
            return;
        }
        for (WebSocketSession session : sessions) {
            if (session.isOpen()) {
                try {
                    synchronized (session) {
                        session.sendMessage(new TextMessage(json));
                    }
                } catch (IOException ex) {
                    sessions.remove(session);
                }
            }
        }
    }

    private void send(WebSocketSession session, Object payload) {
        try {
            synchronized (session) {
                session.sendMessage(new TextMessage(objectMapper.writeValueAsString(payload)));
            }
        } catch (IOException ex) {
            sessions.remove(session);
        }
    }
}
