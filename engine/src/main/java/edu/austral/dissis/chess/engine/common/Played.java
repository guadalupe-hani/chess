package edu.austral.dissis.chess.engine.common;

import java.util.Optional;

public record Played(GameState state, Optional<GameOver> gameOver) implements PlayResult {}
