package messages.message_attributes;

import messages.ConnectionResult;
import messages.EstablishConnection;

import java.util.NoSuchElementException;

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

    public static MessageType fromName(String name) throws NoSuchElementException {
        for(MessageType msg : MessageType.values()){
            if(name.equals(msg.getName())){
                return msg;
            }
        }
        throw new NoSuchElementException();
    }

    public static MessageType fromMessage(Class message) throws NoSuchElementException{
        for(MessageType msg : MessageType.values()){
            if (message.equals(msg.getMessageClass())){
                return msg;
            }
        }
        throw new NoSuchElementException();
    }
}
