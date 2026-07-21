package edu.austral.dissis.chess.engine.chess.rules;

import edu.austral.dissis.chess.engine.chess.ChessPieceType;
import edu.austral.dissis.chess.engine.chess.pieces.Queen;
import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.MoveEffect;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Turn;

public final class PawnPromotionEffect implements MoveEffect {
  @Override
  public Board apply(Board board, Turn turn) {
    Piece piece = board.getPiece(turn.end()).orElse(null);
    if (piece == null
        || piece.type() != ChessPieceType.PAWN
        || (turn.end().y() != 0 && turn.end().y() != board.rows() - 1)) {
      return board;
    }
    return board.withoutPieceAt(turn.end()).withPieceAt(turn.end(), Queen.of(piece.team()));
  }
}
