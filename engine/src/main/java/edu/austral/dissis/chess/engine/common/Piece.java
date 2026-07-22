package edu.austral.dissis.chess.engine.common;

import edu.austral.dissis.chess.engine.common.movement.MovementRule;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public record Piece(PieceType type, Team team, List<MovementRule> rules, boolean moved) {

  public Piece {
    rules = List.copyOf(rules);
  }

  public Set<Position> legalDestinations(Position from, Board board) {
    Set<Position> destinations = new HashSet<>();
    //recorro todas las reglas y pido sus destinos
    for (MovementRule rule : rules) {
      destinations.addAll(rule.destinations(from, board, this)); //se suman destinos de c/u
    }
    return Set.copyOf(destinations);
  }

  // = pero suma attacks
  public Set<Position> attackedSquares(Position from, Board board) {
    Set<Position> attacked = new HashSet<>();
    for (MovementRule rule : rules) {
      attacked.addAll(rule.attacks(from, board, this));
    }
    return Set.copyOf(attacked);
  }

  public Piece markMoved() {
    return new Piece(type, team, rules, true);
  }
}
