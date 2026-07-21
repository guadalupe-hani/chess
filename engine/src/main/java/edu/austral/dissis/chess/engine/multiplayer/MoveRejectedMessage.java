package edu.austral.dissis.chess.engine.multiplayer;

public record MoveRejectedMessage(String reason, long revision) {}
