package edu.austral.dissis.chess.engine.multiplayer;

public record RoleAssignedPayload(String token, PlayerRole role, String gameId, String variantId) {}
