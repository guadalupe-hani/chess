package edu.austral.dissis.chess.engine.app;

import edu.austral.dissis.chess.engine.multiplayer.NetworkConfig;
import edu.austral.dissis.chess.engine.multiplayer.OnlineApplicationSupport;
import edu.austral.dissis.chess.engine.multiplayer.OnlineClient;
import edu.austral.dissis.chess.engine.multiplayer.OnlineGameDefinition;
import edu.austral.dissis.chess.engine.multiplayer.OnlineRegistry;
import javafx.application.Application;
import javafx.stage.Stage;

//modo cliente
public final class OnlineClientApp extends Application {
  private OnlineClient client;

  public static void main(String[] args) {
    launch(args);
  }

  @Override
  public void start(Stage stage) throws Exception {
    OnlineRegistry registry = GameRegistrations.defaultRegistry();
    OnlineGameDefinition game =
        registry.require(NetworkConfig.DEFAULT_GAME_ID, NetworkConfig.DEFAULT_VARIANT_ID);
    //conecta un online client (no crea un srvidor)
    client =
        OnlineClient.connect(
            NetworkConfig.SERVER_HOST, NetworkConfig.SERVER_PORT, "remote-client", false, null);
    OnlineApplicationSupport.start(stage, client, game, registry);
    stage.setOnCloseRequest(event -> client.close());
  }
}
