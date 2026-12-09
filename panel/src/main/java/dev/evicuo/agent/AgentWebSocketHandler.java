package dev.evicuo.agent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;


@Component
public class AgentWebSocketHandler extends TextWebSocketHandler{

    private static final Logger log = LoggerFactory.getLogger(AgentWebSocketHandler.class);

    @Override
    public void afterConnectionEstablished(WebSocketSession session){
        log.info("Connection established");
        log.info("Client ID:" + session.getId());

    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message){
        log.info(message.getPayload());
    }
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus stauts){
        log.info("Client disconnected. ID: " + session.getId());
    }
}
