package edu.austral.dissis.chess.engine.checkers;

import edu.austral.dissis.chess.engine.multiplayer.OnlineGameDefinition;
import edu.austral.dissis.chess.engine.multiplayer.OnlineGameProvider;
import java.util.List;

public final class CheckersOnlineGameProvider implements OnlineGameProvider {
  @Override
  public List<OnlineGameDefinition> definitions() {
    return List.of(
        new OnlineGameDefinition(
            "checkers", "international", () -> new InternationalCheckers().newGame()));
  }
}
