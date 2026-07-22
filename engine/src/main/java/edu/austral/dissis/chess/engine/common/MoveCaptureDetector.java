package edu.austral.dissis.chess.engine.common;

@FunctionalInterface
//contempla caso captura en destino y en pos intermedia
public interface MoveCaptureDetector {
  boolean captured(Board before, Turn turn, Board after, boolean baseCaptured);
}
