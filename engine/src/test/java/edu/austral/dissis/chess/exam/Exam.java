package edu.austral.dissis.chess.exam;

import edu.austral.dissis.chess.test.game.GameTester;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

class Exam {

  @TestFactory
  Stream<DynamicTest> requiredExamTests() {
    return new GameTester(new ChessTestGameRunner()).test();
  }
}
