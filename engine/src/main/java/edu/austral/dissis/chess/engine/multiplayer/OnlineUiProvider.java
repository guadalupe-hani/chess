package edu.austral.dissis.chess.engine.multiplayer;

import javafx.stage.Stage;

public interface OnlineUiProvider {
  boolean supports(String gameId);

  void start(Stage stage, OnlineClient client, OnlineGameDefinition definition);
}
