package edu.austral.dissis.chess.engine.chess.ui;

import edu.austral.dissis.chess.engine.common.Position;
import java.util.HashMap;
import java.util.Map;

public final class PieceIdTracker {

  public record PieceKey(String team, String type) {}

  private record Stored(String id, PieceKey key) {}

  private Map<Position, Stored> previous = new HashMap<>();
  private int counter = 0;

  public Map<Position, String> assign(Map<Position, PieceKey> current) {
    Map<Position, String> result = new HashMap<>();

    Map<String, PieceKey> leftover = new HashMap<>();
    previous.values().forEach(stored -> leftover.put(stored.id(), stored.key()));

    current.forEach(
        (position, key) -> {
          Stored before = previous.get(position);
          if (before != null && before.key().equals(key)) {
            result.put(position, before.id());
            leftover.remove(before.id());
          }
        });

    current.forEach(
        (position, key) -> {
          if (result.containsKey(position)) {
            return;
          }
          String reused = reuseIdFor(key, position, leftover);
          if (reused != null) {
            leftover.remove(reused);
            result.put(position, reused);
          } else {
            result.put(position, newId());
          }
        });

    Map<Position, Stored> next = new HashMap<>();
    result.forEach((position, id) -> next.put(position, new Stored(id, current.get(position))));
    previous = next;

    return result;
  }

  private String newId() {
    return "piece-" + counter++;
  }

  private String reuseIdFor(PieceKey key, Position newPos, Map<String, PieceKey> leftover) {
    String exact =
        leftover.entrySet().stream()
            .filter(entry -> entry.getValue().equals(key))
            .map(Map.Entry::getKey)
            .findFirst()
            .orElse(null);
    if (exact != null) {
      return exact;
    }

    return leftover.entrySet().stream()
        .filter(entry -> entry.getValue().team().equals(key.team()))
        .map(Map.Entry::getKey)
        .findFirst()
        .orElse(null);
  }
}
