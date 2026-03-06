package com.tateti.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Los clientes se suscriben a /topic/...
        config.enableSimpleBroker("/topic");
        // Los mensajes que vienen del cliente deben tener prefijo /app
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Endpoint de conexión WebSocket, con SockJS como fallback
        registry.addEndpoint("/tateti")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }
}
