package edu.austral.dissis.chess.engine.chess.variants.capablanca;

import edu.austral.dissis.chess.engine.chess.ui.ChessApplicationSupport;
import javafx.application.Application;
import javafx.stage.Stage;

public final class CapablancaChessApp extends Application {
  public static void main(String[] args) {
    launch(args);
  }

  @Override
  public void start(Stage stage) {
    ChessApplicationSupport.start(stage, new CapablancaChess());
  }
}
