package edu.austral.dissis.chess.engine.multiplayer;

public record RoleAssignedMessage(PlayerRole role, String gameId, String variantId, String token) {}
