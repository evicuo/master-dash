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
import tools.jackson.core.exc.StreamReadException;

import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


/**
 * Handles the websocket between the panel and an agent
 */
@Component
public class AgentWebSocketHandler extends TextWebSocketHandler{

    private final MessageCodec codec;
    private final AgentConnectionValidator agentConnectionValidator;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public AgentWebSocketHandler(MessageCodec codec, AgentConnectionValidator agentConnectionValidator){
        this.codec = codec;
        this.agentConnectionValidator = agentConnectionValidator;
    }

    private static final Logger log = LoggerFactory.getLogger(AgentWebSocketHandler.class);

    @Override
    public void afterConnectionEstablished(WebSocketSession session){
        log.info("Connection established");
        log.info("Client ID:" + session.getId());
        log.info("Awaiting handshake");
        autoTimeout(session);

    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {
        try {
            Object msg = codec.decode(message.getPayload());
            agentConnectionValidator.handleTextMessage(msg, session, log);

        } catch (StreamReadException e){
            log.info("Unknown message received. Closing websocket ID: " + session.getId());
            session.close();
        } catch (NoSuchElementException e){
            log.info("Unknown message received. Closing websocket ID: " + session.getId());
        }

    }
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status){
        log.info("Client disconnected. ID: " + session.getId());
        if(Agent.INSTANCE.getSession() == session){
            Agent.INSTANCE.validAgentDisconnect();
        }
    }

    /**
     * Method to automatically close a websocket if it doesn't send a text message (in practice, handshake)
     * within 10 seconds
     */
    private void autoTimeout(WebSocketSession session){
        scheduler.schedule(() -> {
            if(session != Agent.INSTANCE.getSession()){
                try {
                    session.close();
                    log.info("Client ID: " + session.getId() + " failed to handshake. Closed websocket");
                } catch (IOException e){
                    log.warn("Failed to close websocket with invalidated client");
                }
            }
        },15, TimeUnit.SECONDS);
    }
}
