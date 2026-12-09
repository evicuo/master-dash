package dev.evicuo.messages;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import messages.message_attributes.MessageType;

import java.util.NoSuchElementException;

/**
 * Helper class to encode/decode messages to/from json strings
 * @author evicuo
 */

public class MessageCodec {


    private static final Gson gson = new Gson();

    /**
     * Encodes a message object to a json string
     * @param message Message object to be converted
     * @return JSON of object as string
     */
    public static String encode(Object message){
        MessageType type = MessageType.fromMessage(message.getClass());
        JsonObject envelope = new JsonObject();
        envelope.addProperty("type", type.getName());
        envelope.add("data", gson.toJsonTree(message));
        return gson.toJson(envelope);
    }

    /**
     * Decodes a JSON string to its message object
     * @param jsonString JSON string to be decoded
     * @return Message object
     */
    public static Object decode(String jsonString){
        JsonObject envelope = JsonParser.parseString(jsonString).getAsJsonObject();
        String type = envelope.get("type").getAsString();
        MessageType msgType = MessageType.fromName(type);
        return gson.fromJson(envelope.get("data"), msgType.getMessageClass());
    }
}
