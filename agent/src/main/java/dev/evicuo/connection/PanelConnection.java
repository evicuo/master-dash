package dev.evicuo.connection;

import dev.evicuo.AgentPlugin;
import dev.evicuo.protocol.messages.MessageCodec;
import org.jspecify.annotations.Nullable;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;

/**
 * Establishes and owns the websocket for the connection to the panel
 */
public class PanelConnection {

    // Token and URL found from config.yml
    private final String url;
    private final String token;

    private WebSocket webSocket;
    AgentPlugin plugin = AgentPlugin.plugin;

    public PanelConnection(){
        url = plugin.cfgManager.config().get().getString("panel-url");
        token = plugin.cfgManager.config().get().getString("token");
    }

    /**
     * Attempts to establish a websocket with panel
     * If accepted, websocket is stored as an attribute of the instance of this class
     * Ran async, doesn't affect main thread
     */
    public void connect(){
        URI uri = URI.create(url);
        HttpClient.newHttpClient().newWebSocketBuilder()
                .buildAsync(uri, new PanelListener())
                .thenAccept(ws -> {
            webSocket = ws;
            plugin.getLogger().info("Connected to panel successfully");
                })
                // Unable to establish connection
                .exceptionally(error -> {
                    plugin.getLogger().warning("Could not connect to panel: " + error.getCause());
                    return null;
                });
    }

    /**
     * Gets the websocket of this instance
     * @return Instance of websocket of this server, or null if connection is not established
     */
    @Nullable
    public WebSocket getWebSocket(){
        if(webSocket != null){
            return webSocket;
        }
        return null;
    }

    /**
     * Sends a message from the client (agent) to the server (panel) as a JSON string
     * @param message Message to be sent
     */
    public void send(Object message){
        if(webSocket != null) {
            webSocket.sendText(MessageCodec.encode(message), true);
        }
    }

    /**
     * Close the connection to the server (panel)
     */
    public void close(){
        if(webSocket != null){
            webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "Server stopping");
        }
    }






}
