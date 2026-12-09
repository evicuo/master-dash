package dev.evicuo.messages;


import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import messages.EstablishConnection;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.List;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TestMessageCodec {
    @BeforeAll
    public void startup(){
    }

    @Test
    public void validEncode(){
        String expected = """
        {
          "type": "establish_connection",
          "data": {
            "protocolVersion": 123,
            "token": "abc",
            "plugins": ["litebans", "vault"]
          }
        }
        """;

        EstablishConnection estConnMsg = new EstablishConnection(123, "abc", List.of("litebans", "vault"));

        String received = MessageCodec.encode(estConnMsg);

        Assertions.assertEquals(JsonParser.parseString(expected), JsonParser.parseString(received));
    }

    @Test
    public void validDecode(){
        String json = """
        {
          "type": "establish_connection",
          "data": {
            "protocolVersion": 123,
            "token": "abc",
            "plugins": ["litebans", "vault"]
          }
        }
        """;

        EstablishConnection estConnMsg = new EstablishConnection(123, "abc", List.of("litebans", "vault"));

        Assertions.assertEquals(estConnMsg, MessageCodec.decode(json));



    }


}
