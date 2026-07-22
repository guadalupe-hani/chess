package edu.austral.dissis.chess.engine.common;

import java.util.ArrayList;
import java.util.List;

//casilla como par de coordenadas (x,y)
public record Position(int x, int y) {

  //desplazarse un paso
  public Position add(int dx, int dy) {
    return new Position(this.x + dx, this.y + dy);
  }

  public Differencial diff(Position other) {
    return new Differencial(this.x - other.x, this.y - other.y);
  }

  //devuevle todas las casillas estrictamente del medio
  public List<Position> middlePositions(Position end) {
    int stepX = Integer.signum(end.x - this.x);
    int stepY = Integer.signum(end.y - this.y);
    List<Position> middle = new ArrayList<>();
    Position current = this.add(stepX, stepY);
    while (!current.equals(end)) {
      middle.add(current);
      current = current.add(stepX, stepY);
    }
    return List.copyOf(middle);
  }

  @Override
  public String toString() {
    return "[x=" + this.x + "][y=" + this.y + "]";
  }
}
