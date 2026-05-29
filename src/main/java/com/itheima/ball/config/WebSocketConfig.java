package com.itheima.ball.config;

import com.itheima.ball.websocket.MatchmakingWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final MatchmakingWebSocketHandler matchmakingWebSocketHandler;

    public WebSocketConfig(final MatchmakingWebSocketHandler matchmakingWebSocketHandler) {
        this.matchmakingWebSocketHandler = matchmakingWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(final WebSocketHandlerRegistry registry) {
        registry.addHandler(matchmakingWebSocketHandler, "/ws/matchmaking")
                .setAllowedOrigins("*");
    }
}
