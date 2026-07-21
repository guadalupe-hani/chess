package edu.austral.dissis.chess.engine.checkers.ui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.austral.dissis.chess.engine.common.Position;
import org.junit.jupiter.api.Test;

class CheckersUiEngineTest {
  @Test
  void redoAvailabilityTracksTheHistoryCursor() {
    CheckersUiEngine engine = new CheckersUiEngine();
    Position from = new Position(1, 6);
    Position to = engine.legalDestinations(from).iterator().next();

    CheckersUiState afterMove = engine.move(from, to);
    assertTrue(afterMove.canUndo());
    assertFalse(afterMove.canRedo());

    CheckersUiState afterUndo = engine.undo();
    assertFalse(afterUndo.canUndo());
    assertTrue(afterUndo.canRedo());

    CheckersUiState afterRedo = engine.redo();
    assertTrue(afterRedo.canUndo());
    assertFalse(afterRedo.canRedo());

    CheckersUiState afterExtraRedo = engine.redo();
    assertTrue(afterExtraRedo.canUndo());
    assertFalse(afterExtraRedo.canRedo());
  }
}
