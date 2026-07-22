package edu.austral.dissis.chess.engine.common;

import java.util.List;
import java.util.Optional;
public record MoveRuleset(
    List<MoveValidation> before,
    List<MoveEffect> effects,
    List<MoveValidation> after,
    MoveCaptureDetector captureDetector) {

  //secuencia de jugada: before -> mov base -> efectos -> after
  public MoveRuleset {
    before = List.copyOf(before);
    effects = List.copyOf(effects);
    after = List.copyOf(after);
    captureDetector =
        captureDetector == null ? (beforeBoard, turn, afterBoard, base) -> base : captureDetector;
  }

  public MoveRuleset(
      List<MoveValidation> before, List<MoveEffect> effects, List<MoveValidation> after) {
    this(before, effects, after, null);
  }

  //para board suelto sin gameState, arma uno y delega
  public MoveResult resolve(Board board, Turn turn) {
    return resolve(new GameState(board, 1, 0), turn);
  }

  //con gameState
  public MoveResult resolve(GameState state, Turn turn) {
    Board board = state.board();
    //primero before
    Optional<String> preError = firstError(before, state, board, turn);
    if (preError.isPresent()) { //si falla alguna validacion corto
      return new IllegalMove(preError.get());
    }
    //si paso before y ejecute movimiento generico
    return switch (board.execute(turn)) {
      case IllegalMove illegal -> illegal;
      case LegalMove base -> finish(base, state, board, turn); //aceptado, sigo a effects y after
    };
  }

  private MoveResult finish(LegalMove base, GameState state, Board before, Turn turn) {
    //aplico efectos sobre tablero con mov base
    Board result = applyEffects(before, base.board(), turn);
    //after: valido resultado final
    Optional<String> postError = firstError(after, state, result, turn);
    return postError.isPresent()
        ? new IllegalMove(postError.get())
        : new LegalMove(result, captureDetector.captured(before, turn, result, base.captured()));
  }

  //aplico efectos en orden
  private Board applyEffects(Board before, Board board, Turn turn) {
    Board result = board;
    for (MoveEffect effect : effects) {
      result = effect.apply(before, result, turn); //le paso before a cada efecto para comparar
    }
    return result;
  }

  //helper
  private Optional<String> firstError(
      List<MoveValidation> rules, GameState state, Board board, Turn turn) {
    return rules.stream()
        .map(rule -> rule.validate(state, board, turn))
        .flatMap(Optional::stream) //descarto vacios, solo mensajes de error
        .findFirst(); //recibo todas las reglas y devuelvo el primer error
  }
}
