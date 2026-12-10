package dev.evicuo.connection;

import com.google.gson.JsonParseException;
import dev.evicuo.AgentPlugin;
import dev.evicuo.protocol.info.ProtocolInfo;
import dev.evicuo.protocol.messages.ConnectionResult;
import dev.evicuo.protocol.messages.EstablishConnection;
import dev.evicuo.protocol.messages.MessageCodec;

import java.io.IOException;
import java.net.http.WebSocket;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.CompletionStage;

/**
 * Listener for websocket between agent and panel once a connection event occurs.
 */

public class PanelListener implements WebSocket.Listener {

    AgentPlugin plugin = AgentPlugin.plugin;

    /**
     * Executed upon the opening of a websocket
     * @param webSocket
     *          the WebSocket that has been connected
     */

    @Override
    public void onOpen(WebSocket webSocket) {
        String token = plugin.cfgManager.config().get().getString("token");
        EstablishConnection connection = new EstablishConnection(ProtocolInfo.PROTOCOL_VERSION,token, List.of("litebans"));
        try{
            String json = MessageCodec.encode(connection);
            webSocket.sendText(json, true);
            plugin.getLogger().info("Establish connection message sent...");

        } catch (NoSuchElementException e){
            plugin.getLogger().warning("Failed to send EstablishConnection message to panel.");
        }

        webSocket.request(1);

    }

    /**
     * Listens for text sent from the panel to the agent, handles accordingly.
     * @param webSocket
     *         the WebSocket on which the data has been received
     * @param data
     *         the data
     * @param last
     *         whether this invocation completes the message
     *
     * @return
     */
    @Override
    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
        try {
            Object unknownMessage = MessageCodec.decode(data.toString());
            if (unknownMessage instanceof ConnectionResult connResultMsg) {
                plugin.getLogger().info("ConnectionResult message received.");
                plugin.getLogger().info("Results: ");
                plugin.getLogger().info("Acceptance Status: " + connResultMsg.accepted());
                plugin.getLogger().info("Reason: " + connResultMsg.message());
            }
        } catch (JsonParseException e){
            plugin.getLogger().warning("Panel sent a message that is not parseable!");
        } catch (NoSuchElementException e){
            plugin.getLogger().warning("Panel sent a message with an invalid message type");
        }
        webSocket.request(1);
        return null;
    }

    /**
     * Listens for an error which occurs within the websocket
     * @param webSocket
     *         the WebSocket on which the error has occurred
     * @param error
     *         the error
     */
    @Override
    public void onError(WebSocket webSocket, Throwable error) {
        plugin.getLogger().warning("An error occurred within the websocket with the panel");
        plugin.getLogger().warning("Error: " + error.getLocalizedMessage());
        WebSocket.Listener.super.onError(webSocket, error);
    }

    /**
     * Listens for closing of websocket and handles accordingly
     * @param webSocket
     *         the WebSocket on which the message has been received
     * @param statusCode
     *         the status code
     * @param reason
     *         the reason
     *
     * @return
     */
    @Override
    public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
        plugin.getLogger().warning("Connection to panel closed.");
        plugin.getLogger().warning("Status code: " + statusCode);
        plugin.getLogger().warning("Reason: " + reason);
        return WebSocket.Listener.super.onClose(webSocket, statusCode, reason);
    }
}
