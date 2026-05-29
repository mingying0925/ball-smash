package com.itheima.ball.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.concurrent.CopyOnWriteArraySet;

@Slf4j
@Component
public class MatchmakingWebSocketHandler extends TextWebSocketHandler {

    private final CopyOnWriteArraySet<WebSocketSession> sessions = new CopyOnWriteArraySet<>();

    @Override
    public void afterConnectionEstablished(final WebSocketSession session) {
        sessions.add(session);
        log.info("WebSocket客户端连接: {}, 当前在线数: {}", session.getId(), sessions.size());
    }

    @Override
    public void afterConnectionClosed(final WebSocketSession session, final CloseStatus status) {
        sessions.remove(session);
        log.info("WebSocket客户端断开: {}, 状态: {}, 当前在线数: {}", session.getId(), status, sessions.size());
    }

    @Override
    protected void handleTextMessage(final WebSocketSession session, final TextMessage message) {
        log.debug("收到WebSocket消息: {}", message.getPayload());
    }

    @Override
    public void handleTransportError(final WebSocketSession session, final Throwable exception) {
        log.error("WebSocket传输错误: sessionId={}", session.getId(), exception);
        sessions.remove(session);
    }

    public void broadcastSquadUpdate(final Long squadId, final Integer joinedSlots, final Integer totalSlots, final Integer status) {
        String payload = String.format(
                "{\"type\":\"squad_update\",\"squadId\":%d,\"joinedSlots\":%d,\"totalSlots\":%d,\"status\":%d}",
                squadId, joinedSlots, totalSlots, status
        );
        TextMessage message = new TextMessage(payload);
        for (WebSocketSession session : sessions) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(message);
                } catch (IOException e) {
                    log.error("广播WebSocket消息失败: sessionId={}", session.getId(), e);
                }
            }
        }
        log.info("广播战局更新: squadId={}, joinedSlots={}/{}", squadId, joinedSlots, totalSlots);
    }
}
