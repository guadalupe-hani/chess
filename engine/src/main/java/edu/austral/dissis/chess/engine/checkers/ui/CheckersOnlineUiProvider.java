package edu.austral.dissis.chess.engine.checkers.ui;

import edu.austral.dissis.chess.engine.multiplayer.OnlineClient;
import edu.austral.dissis.chess.engine.multiplayer.OnlineGameDefinition;
import edu.austral.dissis.chess.engine.multiplayer.OnlineUiProvider;
import javafx.scene.Scene;
import javafx.stage.Stage;

public final class CheckersOnlineUiProvider implements OnlineUiProvider {
  @Override
  public boolean supports(String gameId) {
    return "checkers".equals(gameId);
  }

  @Override
  public void start(Stage stage, OnlineClient client, OnlineGameDefinition definition) {
    stage.setScene(new Scene(new CheckersBoardView(new OnlineCheckersUiEngine(client))));
    stage.show();
  }
}
