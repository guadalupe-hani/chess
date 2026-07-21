package edu.austral.dissis.chess.engine.multiplayer;

import java.util.List;

public record GameSnapshot(
    long revision,
    String gameId,
    String variantId,
    int columns,
    int rows,
    List<PieceSnapshot> pieces,
    String activeTeam,
    PlayerRole role,
    List<LegalMoveSnapshot> legalMoves,
    String winner,
    String error) {
  public GameSnapshot {
    pieces = List.copyOf(pieces);
    legalMoves = List.copyOf(legalMoves);
  }
}
