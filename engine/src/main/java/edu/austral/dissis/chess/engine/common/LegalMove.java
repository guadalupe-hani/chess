package edu.austral.dissis.chess.engine.common;

public record LegalMove(Board board, boolean captured) implements MoveResult {}
