package edu.austral.dissis.chess.engine.chess;

import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.MoveValidation;
import edu.austral.dissis.chess.engine.common.Turn;
import java.util.Optional;

public final class NoSelfCheck implements MoveValidation {

  @Override
  public Optional<String> validate(Board board, Turn turn) {
    return ChessAttacks.isInCheck(board, turn.team())
        ? Optional.of("no podés dejar a tu propio rey en jaque")
        : Optional.empty();
  }
}
