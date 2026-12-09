package dev.evicuo.protocol.messages.message_attributes;

import dev.evicuo.protocol.messages.ConnectionResult;
import dev.evicuo.protocol.messages.EstablishConnection;

import java.util.NoSuchElementException;

/**
 * Enum which defines the message type of a message
 */
public enum MessageType {
    ESTABLISH_CONNECTION("establish_connection", EstablishConnection.class),
    CONNECTION_RESULT("connection_result", ConnectionResult.class);

    private final String name;
    private final Class<?> messageClass;

    private MessageType(String name, Class<?> messageClass){
        this.name = name;
        this.messageClass = messageClass;
    }

    public final String getName(){
        return name;
    }

    public final Class getMessageClass(){
        return messageClass;
    }

    /**
     * Returns a <code>Message Type</code> object from a message type string identifier sent across a JSON string
     * @param name Message type string identifier retrieved from an encoded JSON string
     * @return MessageType object
     * @throws NoSuchElementException
     */
    public static MessageType fromName(String name) throws NoSuchElementException {
        for(MessageType msg : MessageType.values()){
            if(name.equals(msg.getName())){
                return msg;
            }
        }
        throw new NoSuchElementException();
    }

    /**
     * Returns a <code>MessageType</code> object from a Message. Used when encoding said Message
     * @param message Message object of which the message type string identifier is to be retrieved
     * @return String identifier of this message
     * @throws NoSuchElementException
     */
    public static MessageType fromMessage(Class message) throws NoSuchElementException{
        for(MessageType msg : MessageType.values()){
            if (message.equals(msg.getMessageClass())){
                return msg;
            }
        }
        throw new NoSuchElementException();
    }
}
