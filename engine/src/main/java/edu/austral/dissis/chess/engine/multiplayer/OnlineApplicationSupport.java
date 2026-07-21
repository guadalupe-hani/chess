package edu.austral.dissis.chess.engine.multiplayer;

import javafx.application.Platform;
import javafx.stage.Stage;

public final class OnlineApplicationSupport {
  private OnlineApplicationSupport() {}

  public static void start(
      Stage stage, OnlineClient client, OnlineGameDefinition definition, OnlineRegistry registry) {
    String baseTitle = "Online " + definition.variantId();
    stage.setTitle(baseTitle + " - Rol: conectando...");
    client.addRoleListener(
        role ->
            Platform.runLater(() -> stage.setTitle(baseTitle + " - Rol: " + role.displayName())));
    registry.requireUi(definition.gameId()).start(stage, client, definition);
  }
}
