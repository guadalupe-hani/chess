package edu.austral.dissis.chess.engine.multiplayer;

public record MoveRejectedPayload(String reason, long revision) {}
