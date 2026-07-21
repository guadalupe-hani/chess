package edu.austral.dissis.chess.engine.chess.rules;

import edu.austral.dissis.chess.engine.chess.CastlingConfiguration;
import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.MoveEffect;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.common.Turn;

public final class CastlingEffect implements MoveEffect {
  private final CastlingConfiguration configuration;

  public CastlingEffect() {
    this(CastlingConfiguration.standard());
  }

  public CastlingEffect(CastlingConfiguration configuration) {
    this.configuration = configuration;
  }

  @Override
  public Board apply(Board board, Turn turn) {
    return apply(board, board, turn);
  }

  @Override
  public Board apply(Board before, Board board, Turn turn) {
    if (!configuration.isCastling(before, turn)) {
      return board;
    }
    boolean kingSide = configuration.kingSide(turn.start(), turn.end());
    Position rookStart =
        configuration.rookPosition(before, turn.start(), turn.team(), kingSide).orElseThrow();
    Position rookEnd = configuration.finalRookPosition(turn.start(), kingSide);
    Piece rook = before.getPiece(rookStart).orElseThrow();
    return board.withoutPieceAt(rookStart).withPieceAt(rookEnd, rook.markMoved());
  }
}
