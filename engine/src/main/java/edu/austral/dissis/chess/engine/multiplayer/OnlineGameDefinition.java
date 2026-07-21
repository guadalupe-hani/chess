package edu.austral.dissis.chess.engine.multiplayer;

import edu.austral.dissis.chess.engine.common.Game;
import java.util.function.Supplier;

public record OnlineGameDefinition(String gameId, String variantId, Supplier<Game> factory) {
  public Game newGame() {
    return factory.get();
  }
}
