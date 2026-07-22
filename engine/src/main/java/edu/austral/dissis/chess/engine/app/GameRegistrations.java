package edu.austral.dissis.chess.engine.app;

import edu.austral.dissis.chess.engine.checkers.CheckersOnlineGameProvider;
import edu.austral.dissis.chess.engine.checkers.ui.CheckersOnlineUiProvider;
import edu.austral.dissis.chess.engine.chess.ChessOnlineGameProvider;
import edu.austral.dissis.chess.engine.chess.ui.ChessOnlineUiProvider;
import edu.austral.dissis.chess.engine.multiplayer.OnlineRegistry;

//arma catalogo de juegos disponibles
public final class GameRegistrations {
  private GameRegistrations() {}

  //arma un online registry
  public static OnlineRegistry defaultRegistry() {
    OnlineRegistry registry = new OnlineRegistry(); //creo uno vacio
    //variantes
    registry.register(new ChessOnlineGameProvider());
    registry.register(new CheckersOnlineGameProvider());
    //proveedores UI
    registry.register(new ChessOnlineUiProvider());
    registry.register(new CheckersOnlineUiProvider());
    return registry;
  }
}
