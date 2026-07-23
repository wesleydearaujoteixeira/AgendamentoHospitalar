package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Configuração do WebSocket (STOMP) para notificações em tempo real.
 *
 * <ul>
 *   <li>Cliente conecta em {@code ws://localhost:8080/ws}</li>
 *   <li>Assina {@code /topic/notificacoes} para receber os avisos</li>
 * </ul>
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Broker em memória entrega para os inscritos em /topic/*
        config.enableSimpleBroker("/topic");
        // Prefixo de mensagens vindas do cliente para @MessageMapping
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Endpoint nativo (usado pelo @stomp/stompjs no Angular)
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*");

        // Endpoint com fallback SockJS (para navegadores/redes que bloqueiam WS)
        registry.addEndpoint("/ws-sockjs")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }
}
