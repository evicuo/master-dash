package dev.evicuo.protocol.messages;

import java.util.List;

/**
 * A message that is only sent from the client (agent) upon successful websocket connection.
 *
 * @param protocolVersion Current protocol version, retrieved from <code>protocol.src.main.java.dev.evicuo.protocol.info.ProtocolInfo</code>
 * @param token This server's token, retrieved from <code>agent.src.main.java.dev.resources.config</code>
 * @param plugins List of plugins detected on the server for panel to manipulate
 */
public record EstablishConnection(int protocolVersion, String token, List<String> plugins) {
}
