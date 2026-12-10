package dev.evicuo.protocol.messages;

import dev.evicuo.protocol.messages.message_attributes.MessageType;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.exc.JsonNodeException;
import tools.jackson.databind.node.ObjectNode;

import java.util.NoSuchElementException;

/**
 * Class to encode/decode objects to/from JSON strings
 */
@Component
public class MessageCodec {

    private final ObjectMapper objMapper;
    public MessageCodec(ObjectMapper mapper){
        objMapper = mapper;
    }


    /**
     * Encodes a message object into a JSON String
     * @param message The message object to be encoded
     * @return A JSON string to be sent
     * @throws NoSuchElementException <code>MessageType</code> not defined
     * @throws JacksonException Error casting <code>Message</code>> to JSON
     */
    public String encode(Object message) throws NoSuchElementException, JacksonException {
        MessageType msgType = MessageType.fromMessage(message.getClass());
        ObjectNode envelope = objMapper.createObjectNode();
        envelope.put("type", msgType.getName());
        envelope.set("data", objMapper.valueToTree(message));
        String json = objMapper.writeValueAsString(envelope);
        return json;
    }

    /**
     * Decodes a JSON string into a message object
     * @param json JSON string to be decoded
     * @return Object of the message decoded
     * @throws JsonNodeException Error converting string to JSON
     * @throws NoSuchElementException <code>MessageType</code> not defind
     */
    public Object decode(String json) throws JsonNodeException, NoSuchElementException {
        JsonNode envelope = objMapper.readTree(json);
        String type = envelope.get("type").asString();
        JsonNode data = envelope.get("data");
        return objMapper.treeToValue(data, MessageType.fromName(type).getMessageClass());
    }
}
