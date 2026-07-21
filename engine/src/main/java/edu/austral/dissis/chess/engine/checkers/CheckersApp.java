package edu.austral.dissis.chess.engine.checkers;

import edu.austral.dissis.chess.engine.checkers.ui.CheckersBoardView;
import edu.austral.dissis.chess.engine.checkers.ui.CheckersUiEngine;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public final class CheckersApp extends Application {
  public static void main(String[] args) {
    launch(args);
  }

  @Override
  public void start(Stage primaryStage) {
    primaryStage.setTitle("Checkers");
    primaryStage.setScene(new Scene(new CheckersBoardView(new CheckersUiEngine())));
    primaryStage.show();
  }
}
