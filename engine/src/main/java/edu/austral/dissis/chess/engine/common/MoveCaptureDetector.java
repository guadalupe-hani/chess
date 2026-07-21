package edu.austral.dissis.chess.engine.common;

@FunctionalInterface
public interface MoveCaptureDetector {
  boolean captured(Board before, Turn turn, Board after, boolean baseCaptured);
}
