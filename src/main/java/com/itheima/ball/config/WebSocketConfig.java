package com.itheima.ball.config;

import com.itheima.ball.websocket.MatchmakingWebSocketHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final MatchmakingWebSocketHandler matchmakingWebSocketHandler;

    private final List<String> allowedOriginPatterns;

    public WebSocketConfig(
            final MatchmakingWebSocketHandler matchmakingWebSocketHandler,
            @Value("${app.cors.allowed-origins:http://localhost:*}") final String[] allowedOrigins) {
        this.matchmakingWebSocketHandler = matchmakingWebSocketHandler;
        this.allowedOriginPatterns = Arrays.asList(allowedOrigins);
    }

    @Override
    public void registerWebSocketHandlers(final WebSocketHandlerRegistry registry) {
        registry.addHandler(matchmakingWebSocketHandler, "/ws/matchmaking")
                .setAllowedOriginPatterns(allowedOriginPatterns.toArray(new String[0]));
    }
}
