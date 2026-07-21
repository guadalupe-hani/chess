package edu.austral.dissis.chess.engine.checkers;

import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.MoveEffect;
import edu.austral.dissis.chess.engine.common.Turn;

final class CheckersCaptureEffect implements MoveEffect {
  @Override
  public Board apply(Board board, Turn turn) {
    return CheckersMoves.capturedPosition(board, turn).map(board::withoutPieceAt).orElse(board);
  }
}
