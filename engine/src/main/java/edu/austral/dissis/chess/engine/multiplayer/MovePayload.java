package edu.austral.dissis.chess.engine.multiplayer;

public record MovePayload(String token, long revision, int fromX, int fromY, int toX, int toY) {}
