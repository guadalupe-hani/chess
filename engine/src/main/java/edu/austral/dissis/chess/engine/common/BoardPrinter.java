package edu.austral.dissis.chess.engine.common;

import java.util.Comparator;
import java.util.Locale;

public final class BoardPrinter {

  private BoardPrinter() {}

  //diferencia equipos con mayus y minus
  public static String render(Board board) {
    Team upper = upperTeam(board);
    StringBuilder grid = new StringBuilder();
    for (int y = 0; y < board.rows(); y++) {
      appendRow(grid, board, y, upper);
    }
    return grid.toString();
  }

  private static void appendRow(StringBuilder grid, Board board, int y, Team upper) {
    for (int x = 0; x < board.columns(); x++) {
      grid.append(cell(board, new Position(x, y), upper)).append(' ');
    }
    grid.append('\n');
  }

  private static String cell(Board board, Position position, Team upper) {
    return board.getPiece(position).map(piece -> symbol(piece, upper)).orElse(".");
  }

  private static String symbol(Piece piece, Team upper) {
    String initial = String.valueOf(piece.type().symbol());
    return piece.team().equals(upper) ? initial : initial.toLowerCase(Locale.ROOT);
  }

  //decide cual es mayus
  private static Team upperTeam(Board board) {
    return board.pieces().values().stream()
        .map(Piece::team)
        .min(Comparator.comparing(Team::name)) //upper es el menor alfabetic
        .orElse(new Team(""));
  }
}
