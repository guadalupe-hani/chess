package edu.austral.dissis.chess.engine.common;

import edu.austral.dissis.chess.engine.common.movement.Direction;
import edu.austral.dissis.chess.engine.common.movement.LeapRule;
import edu.austral.dissis.chess.engine.common.movement.MovementRule;
import edu.austral.dissis.chess.engine.common.movement.SlideRule;
import java.util.List;

//helper
public final class PieceRules {

  private PieceRules() {}

  //recibe list de direcciones y devuelve list de slideRule
  public static List<MovementRule> slides(List<Direction> directions) {
    return directions.stream().<MovementRule>map(SlideRule::new).toList();
  }

  public static List<MovementRule> leaps(List<Direction> directions) {
    return directions.stream().<MovementRule>map(LeapRule::new).toList();
  }
}
