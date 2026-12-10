package dev.evicuo.sockets;

import dev.evicuo.agent.AgentWebSocketHandler;
import dev.evicuo.protocol.messages.MessageCodec;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
/**
 * Configuration for WebSockets
 */
public class WebSocketConfig implements WebSocketConfigurer {

    private final AgentWebSocketHandler agentWebSocketHandler;

    /**
     * Instantiate web socket handlers
     * @param codec
     */
    public WebSocketConfig(MessageCodec codec, AgentWebSocketHandler agentWebSocketHandler){
        this.agentWebSocketHandler = agentWebSocketHandler;

    }

    /**
     * Register websocket handlers
     * @param registry
     */
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(agentWebSocketHandler, "/agent");
    }
}
