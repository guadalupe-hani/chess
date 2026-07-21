package edu.austral.dissis.chess.engine.checkers;

import edu.austral.dissis.chess.engine.common.PieceType;

public enum CheckersPieceType implements PieceType {
  MAN('M'),
  KING('D');

  private final char symbol;

  CheckersPieceType(char symbol) {
    this.symbol = symbol;
  }

  @Override
  public char symbol() {
    return symbol;
  }
}
