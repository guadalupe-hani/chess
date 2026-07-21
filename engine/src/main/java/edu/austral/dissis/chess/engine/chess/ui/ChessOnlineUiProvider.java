package edu.austral.dissis.chess.engine.chess.ui;

import edu.austral.dissis.chess.engine.multiplayer.OnlineClient;
import edu.austral.dissis.chess.engine.multiplayer.OnlineGameDefinition;
import edu.austral.dissis.chess.engine.multiplayer.OnlineUiProvider;
import javafx.stage.Stage;

public final class ChessOnlineUiProvider implements OnlineUiProvider {
  @Override
  public boolean supports(String gameId) {
    return "chess".equals(gameId);
  }

  @Override
  public void start(Stage stage, OnlineClient client, OnlineGameDefinition definition) {
    ChessApplicationSupport.start(stage, new OnlineChessUiEngine(client), stage.getTitle());
  }
}
