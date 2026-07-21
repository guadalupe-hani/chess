package edu.austral.dissis.chess.engine.chess;

import edu.austral.dissis.chess.engine.chess.variants.capablanca.CapablancaChess;
import edu.austral.dissis.chess.engine.chess.variants.fischer.FischerChess;
import edu.austral.dissis.chess.engine.chess.variants.progressive.ProgressiveChess;
import edu.austral.dissis.chess.engine.chess.variants.standard.StandardChess;
import edu.austral.dissis.chess.engine.multiplayer.OnlineGameDefinition;
import edu.austral.dissis.chess.engine.multiplayer.OnlineGameProvider;
import java.util.List;

public final class ChessOnlineGameProvider implements OnlineGameProvider {
  @Override
  public List<OnlineGameDefinition> definitions() {
    return List.of(
        new OnlineGameDefinition("chess", "standard", () -> new StandardChess().newGame()),
        new OnlineGameDefinition("chess", "progressive", () -> new ProgressiveChess().newGame()),
        new OnlineGameDefinition("chess", "fischer", () -> new FischerChess().newGame()),
        new OnlineGameDefinition("chess", "capablanca", () -> new CapablancaChess().newGame()));
  }
}
