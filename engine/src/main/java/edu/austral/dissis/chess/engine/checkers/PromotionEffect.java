package edu.austral.dissis.chess.engine.checkers;

import edu.austral.dissis.chess.engine.checkers.pieces.King;
import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.MoveEffect;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Turn;

final class PromotionEffect implements MoveEffect {
  @Override
  public Board apply(Board board, Turn turn) {
    Piece piece = board.getPiece(turn.end()).orElse(null);
    if (piece == null
        || piece.type() != CheckersPieceType.MAN
        || !CheckersMoves.isPromotionRow(turn.end(), piece.team(), board.rows())) {
      return board;
    }
    return board.withoutPieceAt(turn.end()).withPieceAt(turn.end(), King.of(piece.team()));
  }
}
