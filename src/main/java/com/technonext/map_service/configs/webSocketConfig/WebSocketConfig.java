package com.technonext.map_service.configs.webSocketConfig;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.support.HttpSessionHandshakeInterceptor;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import com.technonext.map_service.websocket.RouteOptimizationHandler;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final RouteOptimizationHandler routeOptimizationHandler;

    public WebSocketConfig(RouteOptimizationHandler routeOptimizationHandler) {
        this.routeOptimizationHandler = routeOptimizationHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(routeOptimizationHandler, "/ws/route-optimization")
                .setAllowedOrigins("*")
                .addInterceptors(new HttpSessionHandshakeInterceptor());
    }

    @Bean
    public RouteOptimizationHandler routeOptimizationHandler() {
        return new RouteOptimizationHandler();
    }
}
