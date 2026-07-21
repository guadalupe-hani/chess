package edu.austral.dissis.chess.engine.common;

import java.util.List;
import java.util.Optional;

public record MoveRuleset(
    List<MoveValidation> before,
    List<MoveEffect> effects,
    List<MoveValidation> after,
    MoveCaptureDetector captureDetector) {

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

  public MoveResult resolve(Board board, Turn turn) {
    return resolve(new GameState(board, 1, 0), turn);
  }

  public MoveResult resolve(GameState state, Turn turn) {
    Board board = state.board();
    Optional<String> preError = firstError(before, state, board, turn);
    if (preError.isPresent()) {
      return new IllegalMove(preError.get());
    }
    return switch (board.execute(turn)) {
      case IllegalMove illegal -> illegal;
      case LegalMove base -> finish(base, state, board, turn);
    };
  }

  private MoveResult finish(LegalMove base, GameState state, Board before, Turn turn) {
    Board result = applyEffects(before, base.board(), turn);
    Optional<String> postError = firstError(after, state, result, turn);
    return postError.isPresent()
        ? new IllegalMove(postError.get())
        : new LegalMove(result, captureDetector.captured(before, turn, result, base.captured()));
  }

  private Board applyEffects(Board before, Board board, Turn turn) {
    Board result = board;
    for (MoveEffect effect : effects) {
      result = effect.apply(before, result, turn);
    }
    return result;
  }

  private Optional<String> firstError(
      List<MoveValidation> rules, GameState state, Board board, Turn turn) {
    return rules.stream()
        .map(rule -> rule.validate(state, board, turn))
        .flatMap(Optional::stream)
        .findFirst();
  }
}
