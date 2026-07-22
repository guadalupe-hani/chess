package edu.austral.dissis.chess.engine.app;

import edu.austral.dissis.chess.engine.multiplayer.NetworkConfig;
import edu.austral.dissis.chess.engine.multiplayer.OnlineApplicationSupport;
import edu.austral.dissis.chess.engine.multiplayer.OnlineClient;
import edu.austral.dissis.chess.engine.multiplayer.OnlineGameDefinition;
import edu.austral.dissis.chess.engine.multiplayer.OnlineRegistry;
import edu.austral.dissis.chess.engine.multiplayer.OnlineServer;
import javafx.application.Application;
import javafx.stage.Stage;

//arranca la app en modo servidor, javafx
public final class OnlineServerApp extends Application {
  private OnlineServer server;
  private OnlineClient localClient;

  public static void main(String[] args) {
    launch(args);
  }

  @Override
  public void start(Stage stage) throws Exception {
    OnlineRegistry registry = GameRegistrations.defaultRegistry();
    //definicion del juego que toca (lo decide NetworkConfig)
    OnlineGameDefinition game =
        registry.require(NetworkConfig.DEFAULT_GAME_ID, NetworkConfig.DEFAULT_VARIANT_ID);
    //creo el servidor
    server = new OnlineServer(NetworkConfig.SERVER_BIND_HOST, NetworkConfig.SERVER_PORT, game);
    server.start();
    localClient = server.connectLocalWhite(null); //servidor como propio cliente local
    OnlineApplicationSupport.start(stage, localClient, game, registry);
    stage.setOnCloseRequest(event -> close());
  }

  //cierre ordenado
  private void close() {
    if (localClient != null) {
      localClient.close();
    }
    if (server != null) {
      server.close();
    }
  }
}
