package edu.austral.dissis.chess.engine.chess.variants;

import edu.austral.dissis.chess.engine.common.Game;

public interface ChessVariant {
  String id();

  String displayName();

  Game newGame();
}
