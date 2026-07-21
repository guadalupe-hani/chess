package edu.austral.dissis.chess.engine.chess.variants.standard;

import edu.austral.dissis.chess.engine.chess.ui.ChessApplicationSupport;
import javafx.application.Application;
import javafx.stage.Stage;

public final class StandardChessApp extends Application {
  public static void main(String[] args) {
    launch(args);
  }

  @Override
  public void start(Stage primaryStage) {
    ChessApplicationSupport.start(primaryStage, new StandardChess());
  }
}
