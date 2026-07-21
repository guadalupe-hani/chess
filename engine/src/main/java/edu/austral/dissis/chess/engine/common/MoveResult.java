package edu.austral.dissis.chess.engine.common;

public sealed interface MoveResult permits LegalMove, IllegalMove {}
