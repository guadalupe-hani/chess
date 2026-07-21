package edu.austral.dissis.chess.engine.chess;

import edu.austral.dissis.chess.engine.common.PieceType;

public enum ChessPieceType implements PieceType {
  PAWN('P'),
  ROOK('R'),
  KNIGHT('N'),
  BISHOP('B'),
  QUEEN('Q'),
  KING('K'),
  ARCHBISHOP('A'),
  CHANCELLOR('C');

  private final char symbol;

  ChessPieceType(char symbol) {
    this.symbol = symbol;
  }

  @Override
  public char symbol() {
    return symbol;
  }
}
