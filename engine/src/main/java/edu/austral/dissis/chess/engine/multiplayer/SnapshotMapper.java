package edu.austral.dissis.chess.engine.multiplayer;

import edu.austral.dissis.chess.engine.common.Game;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Position;
import java.util.ArrayList;
import java.util.List;

public final class SnapshotMapper {
  private SnapshotMapper() {}

  public static GameSnapshot snapshot(
      Game game,
      OnlineGameDefinition definition,
      long revision,
      PlayerRole role,
      String winner,
      String error) {
    List<PieceSnapshot> pieces = new ArrayList<>();
    game.board().pieces().forEach((position, piece) -> pieces.add(toPiece(position, piece)));
    List<LegalMoveSnapshot> legalMoves = new ArrayList<>();
    if (role.controlsTeam(game.activeTeam().name())) {
      game.board().pieces().entrySet().stream()
          .filter(entry -> entry.getValue().team().equals(game.activeTeam()))
          .forEach(
              entry ->
                  game.legalDestinations(entry.getKey())
                      .forEach(to -> legalMoves.add(toMove(entry.getKey(), to))));
    }
    return new GameSnapshot(
        revision,
        definition.gameId(),
        definition.variantId(),
        game.board().columns(),
        game.board().rows(),
        pieces,
        game.activeTeam().name(),
        role,
        legalMoves,
        winner,
        error);
  }

  private static PieceSnapshot toPiece(Position position, Piece piece) {
    return new PieceSnapshot(piece.team().name(), piece.type().name(), position.x(), position.y());
  }

  private static LegalMoveSnapshot toMove(Position from, Position to) {
    return new LegalMoveSnapshot(from.x(), from.y(), to.x(), to.y());
  }
}
