package edu.austral.dissis.chess.engine.multiplayer;

import edu.austral.dissis.chess.engine.common.Position;

public record MoveCommand(long revision, Position from, Position to) {}
