package dev.evicuo.agent;

import dev.evicuo.protocol.messages.EstablishConnection;
import dev.evicuo.protocol.messages.MessageCodec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;


/**
 * Handles the websocket between the panel and the agent
 */
@Component
public class AgentWebSocketHandler extends TextWebSocketHandler{

    private final MessageCodec codec;
    public AgentWebSocketHandler(MessageCodec codec){
        this.codec = codec;
    }

    private static final Logger log = LoggerFactory.getLogger(AgentWebSocketHandler.class);

    @Override
    public void afterConnectionEstablished(WebSocketSession session){
        log.info("Connection established");
        log.info("Client ID:" + session.getId());

    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message){
        Object msg = codec.decode(message.getPayload());
        if(msg instanceof EstablishConnection estConn){
            log.info("Establish Conn Request Received");
            log.info("Protocol version: " + estConn.protocolVersion());
            log.info("Token: " + estConn.token());
            log.info("Plugins: " + estConn.plugins());
        }

    }
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus stauts){
        log.info("Client disconnected. ID: " + session.getId());
    }
}
