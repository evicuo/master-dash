package dev.evicuo.agent;


import dev.evicuo.protocol.info.ProtocolInfo;
import dev.evicuo.protocol.messages.ConnectionResult;
import dev.evicuo.protocol.messages.EstablishConnection;
import dev.evicuo.protocol.messages.MessageCodec;
import dev.evicuo.protocol.messages.message_attributes.RejectReason;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.net.http.WebSocket;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Handles the handshake between the agent and panel.
 * <p>
 * Checks if panel currently has a websocket with an agent. If true, and connected agent is valid, closes websocket
 * and sends a <code>ConnectionResult</code> with a <code>ALREADY_CONNECTED</code> reason.
 * </p>
 *
 * <p>
 * If a websocket is open with another client, but is not currently a valid agent, sends a <code>ConnectionResult</code> to
 * this agent with a <code>LINE_BUSY</code> reason, allowing this agent to reattempt.
 * </p>
 *
 * <p>
 * If the panel does not have an active and valid agent, validates the message sent from an agent,
 * then checks if the tokens and protocol versions match
 * If match succeeds, new <code>Agent</code> is instantiated, thus no other connections can occur.
 * </p>
 */

@Component
@PropertySource("classpath:agent.properties")
public class AgentConnectionValidator {
    private final MessageCodec codec;
    public AgentConnectionValidator(MessageCodec codec){
        this.codec = codec;
    }

    // Token stored in agent.properties
    @Value("${token}")
    String serverToken;

    int serverProtocolVersion = ProtocolInfo.PROTOCOL_VERSION;

    /**
     * Is the provided message an EstablishConnection message?
     * @param msg Message object
     * @return true/false
     */
    private boolean isEstablishConnectionMessage(Object msg){
        return msg instanceof EstablishConnection;
    }

    /**
     * Checks whether the received token from the <code>EstablishConnection</code> message matches the server-held one
     * @param msg EstablishConnection message
     * @return true/false
     */
    private boolean isTokenValid(EstablishConnection msg){
        return serverToken.equals(msg.token());
    }

    /**
     * Checks whether the received protocol version from the <code>EstablishConnection</code> message matches the server-held one
     * @param msg EstablishConnection message
     * @return true/false
     */
    private boolean isProtocolValid(EstablishConnection msg){
        return serverProtocolVersion == msg.protocolVersion();
    }


    /**
     * Checks whether the panel currently has an active web socket with a valid agent
     * @return true/false
     */
    private boolean isAgentConnected(){
        return Agent.INSTANCE.getSession() != null;
    }

    private TextMessage connectionResultToTextMessage(ConnectionResult connectionResult){
        CharSequence seq = codec.encode(connectionResult);
        TextMessage msg = new TextMessage(seq);
        return msg;

    }

    /**
     * Pipeline for accepting/rejecting an <code>EstablishConnection</code> message
     * <p>
     *      If valid, updates the <code>Agent</code> with the values received from the
     *      <code>EstablishConnection</code> message and sends an accepted
     *      <code>ConnnectionResult</code> message
     * </p>
     *
     * <p>
     *      If invalid, sends a rejected <code>ConnnectionResult</code> message, then closes the websocket
     * </p>
     *
     * @param msg
     * @param webSocket
     * @return
     */
    private synchronized boolean handleEstablishConn(EstablishConnection msg, WebSocketSession webSocket) throws IOException {
        ConnectionResult result;
        if(isAgentConnected()){
            result = new ConnectionResult(false, RejectReason.ALREADY_CONNECTED, "An agent is already connected");
            webSocket.sendMessage(connectionResultToTextMessage(result));
            webSocket.close();
            return false;
        }
        // Do tokens match?
        if(isTokenValid(msg)){
            // Do protocols match?
            if(isProtocolValid(msg)){
                // Valid connection. Setup AGENT
                Agent.INSTANCE.setProtocolVersion(msg.protocolVersion());
                Agent.INSTANCE.setToken(msg.token());
                Agent.INSTANCE.setSession(webSocket);

                result = new ConnectionResult(true, RejectReason.NOT_APPLICABLE, "Success");
                // Send accepted ConnectionResult to Agent
                webSocket.sendMessage(connectionResultToTextMessage(result));

                 return true;
            } else {
                 result = new ConnectionResult(false, RejectReason.OUTDATED_VERSION, "Outdated protocol version!");
            }
        } else {
            result = new ConnectionResult(false, RejectReason.BAD_TOKEN, "Tokens do not match");
        }

        webSocket.sendMessage(connectionResultToTextMessage(result));

        // Close websocket
        webSocket.close(CloseStatus.NORMAL);
        // Handshake fail
        return false;
    }

    /**
     * Pipeline for accepting any valid message, then performing appropriate actions
     * @param unknownMessage Message object received across websocket
     * @param ws Websocket of which the message was received from
     */
    public void handleTextMessage(Object unknownMessage, WebSocketSession ws, Logger log) throws IOException {
        if(isEstablishConnectionMessage(unknownMessage)){
            EstablishConnection message = (EstablishConnection) unknownMessage;

            if(handleEstablishConn(message, ws)){
                log.info("Establish Conn Request Accepted");
                log.info("Protocol version: " + message.protocolVersion());
                log.info("Token: " + message.token());
                log.info("Plugins: " + message.plugins());
            }


        } else {
            if(ws == Agent.INSTANCE.getSession()){
                // TODO-valid agent, not an estconn message, handle elsewhere
            } else {
                // Message is from an unregistered agent
                ws.close();
            }
        }

    }



}
