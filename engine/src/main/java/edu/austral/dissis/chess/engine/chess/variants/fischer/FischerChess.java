package edu.austral.dissis.chess.engine.chess.variants.fischer;

import edu.austral.dissis.chess.engine.chess.CastlingConfiguration;
import edu.austral.dissis.chess.engine.chess.ChessRules;
import edu.austral.dissis.chess.engine.chess.ChessTeams;
import edu.austral.dissis.chess.engine.chess.pieces.Bishop;
import edu.austral.dissis.chess.engine.chess.pieces.King;
import edu.austral.dissis.chess.engine.chess.pieces.Knight;
import edu.austral.dissis.chess.engine.chess.pieces.Pawn;
import edu.austral.dissis.chess.engine.chess.pieces.Queen;
import edu.austral.dissis.chess.engine.chess.pieces.Rook;
import edu.austral.dissis.chess.engine.chess.variants.ChessVariant;
import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.Game;
import edu.austral.dissis.chess.engine.common.MoveRuleset;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.common.StandardTurnPolicy;
import edu.austral.dissis.chess.engine.common.Team;
import edu.austral.dissis.chess.engine.common.movement.Direction;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;

public final class FischerChess implements ChessVariant {
  private static final int SIZE = 8;
  private static final CastlingConfiguration CASTLING = CastlingConfiguration.standard();
  private final Random random;

  public FischerChess() {
    this(new Random());
  }

  public FischerChess(Random random) {
    this.random = random;
  }

  @Override
  public String id() {
    return "fischer";
  }

  @Override
  public String displayName() {
    return "Fischer Random (Chess960)";
  }

  @Override
  public Game newGame() {
    MoveRuleset ruleset = ChessRules.standard(CASTLING);
    return new Game(
        initialBoard(fischerBackRank()),
        List.of(ChessTeams.WHITE, ChessTeams.BLACK),
        new StandardTurnPolicy(),
        ruleset,
        ChessRules.standardWinConditions(ruleset));
  }

  List<Function<Team, Piece>> fischerBackRank() {
    Function<Team, Piece>[] rank = newRank();
    placeBishops(rank);
    placeAtRandomEmpty(rank, Queen::of);
    placeAtRandomEmpty(rank, Knight::of);
    placeAtRandomEmpty(rank, Knight::of);
    placeRooksAndKing(rank);
    return List.of(rank);
  }

  private Board initialBoard(List<Function<Team, Piece>> backRank) {
    Map<Position, Piece> pieces = new HashMap<>();
    placeArmy(pieces, ChessTeams.WHITE, Direction.N, 7, 6, backRank);
    placeArmy(pieces, ChessTeams.BLACK, Direction.S, 0, 1, backRank);
    return new Board(SIZE, SIZE, pieces);
  }

  private void placeArmy(
      Map<Position, Piece> board,
      Team team,
      Direction forward,
      int backRow,
      int pawnRow,
      List<Function<Team, Piece>> backRank) {
    for (int x = 0; x < SIZE; x++) {
      board.put(new Position(x, backRow), backRank.get(x).apply(team));
      board.put(new Position(x, pawnRow), Pawn.of(team, forward));
    }
  }

  @SuppressWarnings("unchecked")
  private Function<Team, Piece>[] newRank() {
    return new Function[SIZE];
  }

  private void placeBishops(Function<Team, Piece>[] rank) {
    rank[2 * random.nextInt(4)] = Bishop::of;
    rank[2 * random.nextInt(4) + 1] = Bishop::of;
  }

  private void placeAtRandomEmpty(Function<Team, Piece>[] rank, Function<Team, Piece> factory) {
    List<Integer> empties = emptyIndices(rank);
    rank[empties.get(random.nextInt(empties.size()))] = factory;
  }

  private void placeRooksAndKing(Function<Team, Piece>[] rank) {
    List<Integer> empties = emptyIndices(rank);
    rank[empties.get(0)] = Rook::of;
    rank[empties.get(1)] = team -> King.of(team, CASTLING);
    rank[empties.get(2)] = Rook::of;
  }

  private List<Integer> emptyIndices(Function<Team, Piece>[] rank) {
    List<Integer> empties = new ArrayList<>();
    for (int i = 0; i < SIZE; i++) {
      if (rank[i] == null) {
        empties.add(i);
      }
    }
    return empties;
  }
}
