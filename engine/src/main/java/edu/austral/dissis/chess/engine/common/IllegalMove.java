package edu.austral.dissis.chess.engine.common;

public record IllegalMove(String reason) implements MoveResult {}
