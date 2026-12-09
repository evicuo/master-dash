package messages;

import java.util.List;

public record EstablishConnection(int protocolVersion, String token, List<String> plugins) {}
