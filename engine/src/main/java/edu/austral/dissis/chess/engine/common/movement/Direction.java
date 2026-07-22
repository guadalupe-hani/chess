package edu.austral.dissis.chess.engine.common.movement;

import edu.austral.dissis.chess.engine.common.Position;
import java.util.List;

// vector de desplazamiento en el tablero
public record Direction(int dx, int dy) {

  public static final Direction N = new Direction(0, -1);
  public static final Direction S = new Direction(0, 1);
  public static final Direction E = new Direction(1, 0);
  public static final Direction W = new Direction(-1, 0);
  public static final Direction NE = new Direction(1, -1);
  public static final Direction NW = new Direction(-1, -1);
  public static final Direction SE = new Direction(1, 1);
  public static final Direction SW = new Direction(-1, 1);

  public static final List<Direction> ORTHOGONAL = List.of(N, S, E, W);
  public static final List<Direction> DIAGONAL = List.of(NE, NW, SE, SW);
  public static final List<Direction> ALL = List.of(N, S, E, W, NE, NW, SE, SW);

  //dada una posicion devuelve la siguiente en esa direcc
  public Position from(Position position) {
    return position.add(dx, dy);
  }
}
