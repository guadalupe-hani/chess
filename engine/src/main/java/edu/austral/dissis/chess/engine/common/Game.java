package edu.austral.dissis.chess.engine.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public final class Game implements Playable {

  private final List<Team> teams;
  private final TurnPolicy turnPolicy; //reglas
  private final MoveRuleset ruleset; //jugadas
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
    //exclusivo checkers
    if (state().continuation().map(c -> !c.requiredStart().equals(turn.start())).orElse(false)) {
      return new Rejected("Debe continuar la captura con la misma pieza");
    }
    return switch (ruleset.resolve(state(), turn)) {
      case IllegalMove illegal -> new Rejected(illegal.reason());
      case LegalMove legal -> {
        GameState next = advanceTo(legal, turn); //avanzo el historial
        yield new Played(next, winner(next));
      }
    };
  }

  private GameState advanceTo(LegalMove legal, Turn turn) {
    //turn policy calcula prox estado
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
        .findFirst(); //prgunto todas las win cond y me quedo con la primera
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
    //hay captura en curso y no arranca de la obligada -> no hay mov legales
    if (state().continuation().map(c -> !c.requiredStart().equals(from)).orElse(false)) {
      return Set.of();
    }
    Board board = board();
    return board
        .getPiece(from)
        .filter(piece -> piece.team().equals(activeTeam()))
        //si pasa los filtros
        .map(
            piece ->
                piece.legalDestinations(from, board).stream() //filtra todas las posibles
                    .filter(
                        to ->
                            ruleset.resolve(state(), new Turn(from, to, activeTeam()))
                                instanceof LegalMove) //filtra los realmente legales a To
                    .collect(Collectors.toUnmodifiableSet()))
        .orElseGet(Set::of); //caso no hay pieza o es del otro equipo
  }

  //para arrancar en una pos particular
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
    return teams.get((state().turnNumber() - 1) % teams.size()); //indices matchea equipos
  }

  public List<Team> teams() {
    return teams;
  }
}
