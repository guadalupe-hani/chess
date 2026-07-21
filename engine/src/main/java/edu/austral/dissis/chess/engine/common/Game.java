package edu.austral.dissis.chess.engine.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public final class Game implements Playable {

  private final List<Team> teams;
  private final TurnPolicy turnPolicy;
  private final MoveRuleset ruleset;
  private final List<WinCondition> winConditions;

  private final List<GameState> history;
  private int cursor;

  public Game(
      Board initialBoard,
      List<Team> teams,
      TurnPolicy turnPolicy,
      MoveRuleset ruleset,
      List<WinCondition> winConditions) {
    this.teams = List.copyOf(teams);
    this.turnPolicy = turnPolicy;
    this.ruleset = ruleset;
    this.winConditions = List.copyOf(winConditions);
    this.history = new ArrayList<>();
    this.history.add(new GameState(initialBoard, 1, 0));
    this.cursor = 0;
  }

  @Override
  public PlayResult play(Turn turn) {
    if (!activeTeam().equals(turn.team())) {
      return new Rejected("No es el turno de " + turn.team().name());
    }
    if (state().continuation().map(c -> !c.requiredStart().equals(turn.start())).orElse(false)) {
      return new Rejected("Debe continuar la captura con la misma pieza");
    }
    return switch (ruleset.resolve(state(), turn)) {
      case IllegalMove illegal -> new Rejected(illegal.reason());
      case LegalMove legal -> {
        GameState next = advanceTo(legal, turn);
        yield new Played(next, winner(next));
      }
    };
  }


  private GameState advanceTo(LegalMove legal, Turn turn) {
    GameState following =
        turnPolicy.afterMove(state(), legal.board(), turn, legal.captured(), ruleset);

    history.subList(cursor + 1, history.size()).clear();
    history.add(following);
    cursor = history.size() - 1;
    return following;
  }

  private Optional<GameOver> winner(GameState next) {
    return winConditions.stream()
        .map(condition -> condition.check(next, next.board(), teams))
        .flatMap(Optional::stream)
        .findFirst();
  }

  public boolean undo() {
    if (!canUndo()) {
      return false;
    }
    cursor--;
    return true;
  }

  public boolean redo() {
    if (!canRedo()) {
      return false;
    }
    cursor++;
    return true;
  }

  public boolean canUndo() {
    return cursor > 0;
  }

  public boolean canRedo() {
    return cursor < history.size() - 1;
  }

  public Set<Position> legalDestinations(Position from) {
    if (state().continuation().map(c -> !c.requiredStart().equals(from)).orElse(false)) {
      return Set.of();
    }
    Board board = board();
    return board
        .getPiece(from)
        .filter(piece -> piece.team().equals(activeTeam()))
        .map(
            piece ->
                piece.legalDestinations(from, board).stream()
                    .filter(
                        to ->
                            ruleset.resolve(state(), new Turn(from, to, activeTeam()))
                                instanceof LegalMove)
                    .collect(Collectors.toUnmodifiableSet()))
        .orElseGet(Set::of);
  }

  public Game withBoard(Board newBoard) {
    return new Game(newBoard, teams, turnPolicy, ruleset, winConditions);
  }

  public GameState state() {
    return history.get(cursor);
  }

  public Board board() {
    return state().board();
  }

  public Team activeTeam() {
    return teams.get((state().turnNumber() - 1) % teams.size());
  }

  public List<Team> teams() {
    return teams;
  }
}
