package com.example.ricky_backend_final;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@SpringBootApplication
@EnableWebSocketMessageBroker
public class RickyBackendFinalApplication implements WebSocketMessageBrokerConfigurer {

    public static void main(String[] args) {
        SpringApplication.run(RickyBackendFinalApplication.class, args);
        System.out.println("🚗 Ricky Backend Server Started Successfully!");
        System.out.println("📡 Server running on: http://localhost:8080");
        System.out.println("🌐 WebSocket enabled for real-time updates");
        System.out.println("📋 API Base URL: http://localhost:8080/api");
        System.out.println("🔌 WebSocket endpoints:");
        System.out.println("   - SOS Alerts: /ws-ricky");
        System.out.println("   - Live Location: /ws-ricky");
        System.out.println("📱 SMS Service: Ready for Fast2SMS integration");
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic");
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws-ricky")
                .setAllowedOrigins("http://localhost:5173", "http://localhost:3000", "*")
                .withSockJS();
    }
}
