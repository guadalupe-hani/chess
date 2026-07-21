package edu.austral.dissis.chess.engine.chess.ui;

import edu.austral.dissis.chess.gui.GameInputEvent;
import edu.austral.dissis.chess.gui.GameState;
import edu.austral.dissis.chess.gui.Position;
import io.reactivex.rxjava3.core.Observable;
import java.util.Set;

public interface ChessUiController {
  Observable<GameState> process(Observable<GameInputEvent> inputs);

  Set<Position> legalDestinations(Position from);
}
