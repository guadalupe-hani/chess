package edu.austral.dissis.chess.engine.chess;

import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.common.Team;
import edu.austral.dissis.chess.engine.common.Turn;
import java.util.Comparator;
import java.util.Optional;

public record CastlingConfiguration(
    int queenSideKingFile, int queenSideRookFile, int kingSideKingFile, int kingSideRookFile) {

  public static CastlingConfiguration standard() {
    return new CastlingConfiguration(2, 3, 6, 5);
  }

  public static CastlingConfiguration capablanca() {
    return new CastlingConfiguration(2, 3, 8, 7);
  }

  public boolean isCastling(Board board, Turn turn) {
    return board
        .getPiece(turn.start())
        .map(piece -> piece.type() == ChessPieceType.KING)
        .filter(ignored -> isFinalKingSquare(turn.end(), turn.start().y()))
        .filter(
            ignored ->
                rookPosition(board, turn.start(), turn.team(), kingSide(turn.start(), turn.end()))
                    .isPresent())
        .map(ignored -> true)
        .orElse(false);
  }

  public boolean isFinalKingSquare(Position position, int row) {
    return position.y() == row
        && (position.x() == queenSideKingFile || position.x() == kingSideKingFile);
  }

  public boolean kingSide(Position kingStart, Position kingEnd) {
    return kingEnd.x() == kingSideKingFile;
  }

  public int finalRookFile(boolean kingSide) {
    return kingSide ? kingSideRookFile : queenSideRookFile;
  }

  public Optional<Position> rookPosition(
      Board board, Position kingStart, Team team, boolean kingSide) {
    return board.pieces().entrySet().stream()
        .filter(entry -> entry.getKey().y() == kingStart.y())
        .filter(entry -> entry.getValue().type() == ChessPieceType.ROOK)
        .filter(entry -> entry.getValue().team().equals(team))
        .filter(entry -> !entry.getValue().moved())
        .filter(
            entry ->
                kingSide ? entry.getKey().x() > kingStart.x() : entry.getKey().x() < kingStart.x())
        .sorted(Comparator.comparingInt(entry -> Math.abs(entry.getKey().x() - kingStart.x())))
        .map(entry -> entry.getKey())
        .findFirst();
  }

  public Position finalKingPosition(Position kingStart, boolean kingSide) {
    return new Position(kingSide ? kingSideKingFile : queenSideKingFile, kingStart.y());
  }

  public Position finalRookPosition(Position kingStart, boolean kingSide) {
    return new Position(finalRookFile(kingSide), kingStart.y());
  }
}
