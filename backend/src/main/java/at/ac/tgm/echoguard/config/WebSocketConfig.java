package at.ac.tgm.echoguard.config;


import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;


/**
 * WebSocket Configuration für EchoGuard
 * STOMP-Protokoll für bidirektionale Kommunikation
 */
@Configuration
@EnableWebSocketMessageBroker  // Aktiviert STOMP WebSocket
@EnableScheduling            // Für @Scheduled in NoiseWebSocketService
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Endpunkt für SockJS/STOMP-Verbindung
        // Client verbindet sich über: ws://<ip>:8080/ws/noise
        registry.addEndpoint("/ws/noise")
                .setAllowedOrigins("*")  // TODO: In Produktion einschränken auf Frontend-URL
                .withSockJS();           // Fallback für Browser ohne native WebSocket-Unterstützung
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }
}
