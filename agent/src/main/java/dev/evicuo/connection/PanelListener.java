package dev.evicuo.connection;

import dev.evicuo.AgentPlugin;
import dev.evicuo.protocol.info.ProtocolInfo;
import dev.evicuo.protocol.messages.EstablishConnection;
import dev.evicuo.protocol.messages.MessageCodec;

import java.net.http.WebSocket;
import java.util.List;
import java.util.concurrent.CompletionStage;

public class PanelListener implements WebSocket.Listener {

    AgentPlugin plugin = AgentPlugin.plugin;
    @Override
    public void onOpen(WebSocket webSocket) {
        String token = plugin.cfgManager.config().get().getString("token");
        EstablishConnection connection = new EstablishConnection(ProtocolInfo.PROTOCOL_VERSION,token, List.of("litebans"));
        String json = MessageCodec.encode(connection);

        webSocket.sendText(json, true);

        plugin.getLogger().info("Establish connection message sent...");

    }

    @Override
    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
        return WebSocket.Listener.super.onText(webSocket, data, last);
    }

    @Override
    public void onError(WebSocket webSocket, Throwable error) {
        WebSocket.Listener.super.onError(webSocket, error);
    }

    @Override
    public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
        return WebSocket.Listener.super.onClose(webSocket, statusCode, reason);
    }
}
