package edu.austral.dissis.chess.engine.common;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public record Board(int columns, int rows, Map<Position, Piece> pieces) {

  public Board {
    pieces = Map.copyOf(pieces);
  }

  public Optional<Piece> getPiece(Position position) {
    return Optional.ofNullable(pieces.get(position));
  }

  public boolean isInside(Position position) {
    return position.x() >= 0 && position.x() < columns && position.y() >= 0 && position.y() < rows;
  }

  public boolean isEmpty(Position position) {
    return isInside(position) && !pieces.containsKey(position);
  }

  public boolean hasEnemyOf(Position position, Team team) {
    return getPiece(position).map(piece -> !piece.team().equals(team)).orElse(false);
  }

  //mueve una pieza
  public MoveResult execute(Turn turn) {
    Optional<String> error = validate(turn);
    if (error.isPresent()) {
      return new IllegalMove(error.get());
    }
    Piece piece = getPiece(turn.start()).orElseThrow();
    Board next = withoutPieceAt(turn.start()).withPieceAt(turn.end(), piece.markMoved());
    //tablero viejo
    boolean captured =
        getPiece(turn.end()).map(existing -> !existing.team().equals(turn.team())).orElse(false);
    return new LegalMove(next, captured);
  }

  private Optional<String> validate(Turn turn) {
    Optional<Piece> maybe = getPiece(turn.start());
    if (maybe.isEmpty()) {
      return Optional.of("No hay pieza en " + turn.start());
    }
    Piece piece = maybe.get();
    if (!piece.team().equals(turn.team())) {
      return Optional.of("La pieza en " + turn.start() + " no es del equipo en juego");
    }
    return legalityError(piece, turn);
  }

  private Optional<String> legalityError(Piece piece, Turn turn) {
    boolean legal = piece.legalDestinations(turn.start(), this).contains(turn.end()); //pos destino esta entre permitidos?
    return legal
        ? Optional.empty()
        : Optional.of("Movimiento ilegal de " + turn.start() + " a " + turn.end());
  }

  //agregar una pieza
  public Board withPieceAt(Position position, Piece piece) {
    Map<Position, Piece> copy = new HashMap<>(pieces);
    copy.put(position, piece);
    return new Board(columns, rows, copy);
  }

  //sacar una pieza
  public Board withoutPieceAt(Position position) {
    Map<Position, Piece> copy = new HashMap<>(pieces);
    copy.remove(position);
    return new Board(columns, rows, copy);
  }
}
