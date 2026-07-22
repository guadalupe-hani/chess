package edu.austral.dissis.chess.engine.common;

//lleva team para validar no mover piezas ajenas
public record Turn(Position start, Position end, Team team) {}
