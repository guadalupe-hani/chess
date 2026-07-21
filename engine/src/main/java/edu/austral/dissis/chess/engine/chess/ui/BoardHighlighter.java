package edu.austral.dissis.chess.engine.chess.ui;

import edu.austral.dissis.chess.gui.Position;
import edu.austral.dissis.chess.gui.SquareView;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

//pinta la pieza seleccionada y sus destinos legales
public final class BoardHighlighter {
  private static final Color HIGHLIGHT = Color.web("#4CAF50");
  private static final Color LIGHT_SQUARE = Color.WHITE;
  private static final Color DARK_SQUARE = Color.GREY;

  private final ChessUiController engine;
  private final Map<Position, SquareView> squares = new HashMap<>();
  private Position selected;

  public BoardHighlighter(ChessUiController engine) {
    this.engine = engine;
  }

  public void install(Pane root) {
    root.addEventFilter(MouseEvent.MOUSE_CLICKED, event -> onClick(root, event));
  }

  private void onClick(Pane root, MouseEvent event) {
    indexSquares(root);
    Position clicked = squareAt(event);
    if (clicked != null) {
      updateSelection(clicked);
    }
    Platform.runLater(
        () -> {
          indexSquares(root);
          repaint();
        });
  }

  private void updateSelection(Position clicked) {
    if (clicked.equals(selected) || selected != null) {
      selected = null;
    } else if (!engine.legalDestinations(clicked).isEmpty()) {
      selected = clicked;
    }
  }

  private void repaint() {
    Set<Position> destinations = selected == null ? Set.of() : engine.legalDestinations(selected);
    squares.forEach(
        (position, square) -> {
          boolean highlighted = position.equals(selected) || destinations.contains(position);
          square.setFill(highlighted ? HIGHLIGHT : baseColor(position));
        });
  }

  private static Color baseColor(Position position) {
    return position.isEven() ? DARK_SQUARE : LIGHT_SQUARE;
  }

  private Position squareAt(MouseEvent event) {
    return squares.entrySet().stream()
        .filter(
            entry ->
                entry
                    .getValue()
                    .localToScene(entry.getValue().getBoundsInLocal())
                    .contains(event.getSceneX(), event.getSceneY()))
        .map(Map.Entry::getKey)
        .findFirst()
        .orElse(null);
  }

  private void indexSquares(Parent root) {
    squares.clear();
    collect(root);
  }

  private void collect(Parent parent) {
    for (Node node : parent.getChildrenUnmodifiable()) {
      if (node instanceof SquareView square) {
        square.fillProperty().unbind();
        squares.put(positionOf(square), square);
      } else if (node instanceof Parent child) {
        collect(child);
      }
    }
  }

  private static Position positionOf(SquareView square) {
    try {
      Field field = SquareView.class.getDeclaredField("position");
      field.setAccessible(true);
      return (Position) field.get(square);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("chess-ui cambió: SquareView ya no tiene 'position'", e);
    }
  }
}
