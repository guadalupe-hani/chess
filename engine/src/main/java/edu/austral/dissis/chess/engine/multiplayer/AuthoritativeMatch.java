package edu.austral.dissis.chess.engine.multiplayer;

import edu.austral.dissis.chess.engine.common.Game;
import edu.austral.dissis.chess.engine.common.GameOver;
import edu.austral.dissis.chess.engine.common.PlayResult;
import edu.austral.dissis.chess.engine.common.Played;
import edu.austral.dissis.chess.engine.common.Rejected;
import edu.austral.dissis.chess.engine.common.Team;
import edu.austral.dissis.chess.engine.common.Turn;

//partida del servidor, estado verdadero del juego
public final class AuthoritativeMatch {
  private final OnlineGameDefinition definition;
  private final Game game;
  private long revision; //numero de version del tablero
  private String winner;

  public AuthoritativeMatch(OnlineGameDefinition definition) {
    this.definition = definition;
    this.game = definition.newGame();
  }

  public synchronized GameSnapshot snapshot(PlayerRole role) {
    return SnapshotMapper.snapshot(game, definition, revision, role, winner, null);
  }

  public synchronized MoveResult apply(PlayerRole role, MoveCommand command) {
    if (role == PlayerRole.SPECTATOR) {
      return MoveResult.failure("Los espectadores no pueden mover");
    }
    if (winner != null) {
      return MoveResult.failure("La partida ya terminó");
    }
    if (command.revision() != revision) {
      return MoveResult.failure("El tablero está desactualizado");
    }
    Team team = teamFor(role);
    PlayResult result = game.play(new Turn(command.from(), command.to(), team));
    if (result instanceof Rejected rejected) {
      return MoveResult.failure(rejected.reason());
    }
    Played played = (Played) result;
    revision++;
    winner = played.gameOver().map(GameOver::winner).map(Team::name).orElse(null);
    return MoveResult.success();
  }

  //traduce rol de red al team interno del juego
  private Team teamFor(PlayerRole role) {
    return game.teams().get(role == PlayerRole.WHITE ? 0 : 1);
  }

  //rta del servidor
  public record MoveResult(boolean accepted, String reason) {
    static MoveResult success() {
      return new MoveResult(true, null);
    }

    static MoveResult failure(String reason) {
      return new MoveResult(false, reason);
    }
  }
}
