package edu.austral.dissis.chess.engine.multiplayer;

import java.util.List;

public interface OnlineGameProvider {
  List<OnlineGameDefinition> definitions();
}
