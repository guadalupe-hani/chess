package edu.austral.dissis.chess.engine.multiplayer;

import java.util.ArrayList;
import java.util.List;

public final class OnlineRegistry {
  private final List<OnlineGameDefinition> definitions = new ArrayList<>();
  private final List<OnlineUiProvider> uiProviders = new ArrayList<>();

  public void register(OnlineGameProvider provider) {
    definitions.addAll(provider.definitions());
  }

  public void register(OnlineUiProvider provider) {
    uiProviders.add(provider);
  }

  public OnlineGameDefinition require(String gameId, String variantId) {
    return definitions.stream()
        .filter(d -> d.gameId().equals(gameId) && d.variantId().equals(variantId))
        .findFirst()
        .orElseThrow(
            () ->
                new IllegalStateException(
                    "No hay un juego registrado para gameId='"
                        + gameId
                        + "' variantId='"
                        + variantId
                        + "'"));
  }

  public OnlineUiProvider requireUi(String gameId) {
    return uiProviders.stream()
        .filter(provider -> provider.supports(gameId))
        .findFirst()
        .orElseThrow(
            () ->
                new IllegalStateException(
                    "No hay una UI online registrada para gameId='" + gameId + "'"));
  }
}
