package edu.austral.dissis.chess.engine.multiplayer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.core.type.TypeReference;
import edu.austral.ingsis.clientserver.Message;
import edu.austral.ingsis.clientserver.serialization.json.JsonDeserializer;
import edu.austral.ingsis.clientserver.serialization.json.JsonSerializer;
import org.junit.jupiter.api.Test;

class OnlineMultiplayerTest {
  @Test
  void officialJsonTransportRoundTripsMessages() {
    MovePayload payload = new MovePayload("token", 4, 1, 2, 3, 4);
    byte[] bytes = new JsonSerializer().serialize(new Message<>(OnlineMessageTypes.MOVE, payload));
    Message<MovePayload> message =
        new JsonDeserializer().deserialize(bytes, new TypeReference<Message<MovePayload>>() {});
    assertEquals(OnlineMessageTypes.MOVE, message.getType());
    assertEquals(4, message.getPayload().revision());
    assertEquals(3, message.getPayload().toX());
  }
}
