package edu.austral.dissis.chess.engine.checkers.ui;

import edu.austral.dissis.chess.engine.checkers.CheckersPieceType;
import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Position;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

public final class CheckersBoardView extends BorderPane {
  private static final double SQUARE = 64;
  private final CheckersUiController engine;
  private final GridPane boardView = new GridPane();
  private final Label status = new Label();
  private final Button undoButton = new Button("Undo");
  private final Button redoButton = new Button("Redo");
  private Position selected;

  public CheckersBoardView(CheckersUiController engine) {
    this.engine = engine;
    engine.addStateListener(this::render);
    undoButton.setOnAction(
        event -> {
          selected = null;
          render(engine.undo());
        });
    redoButton.setOnAction(
        event -> {
          selected = null;
          render(engine.redo());
        });
    HBox controls = new HBox(8, undoButton, redoButton, status);
    controls.setAlignment(Pos.CENTER);
    setTop(controls);
    setCenter(boardView);
    render(engine.state());
  }

  private void render(CheckersUiState state) {
    undoButton.setDisable(!state.canUndo());
    redoButton.setDisable(!state.canRedo());
    boardView.getChildren().clear();
    Board board = state.board();
    for (int y = 0; y < board.rows(); y++) {
      for (int x = 0; x < board.columns(); x++) {
        Position position = new Position(x, y);
        boardView.add(square(position, board.getPiece(position).orElse(null)), x, y);
      }
    }
    status.setText(
        state
            .gameOver()
            .map(over -> "Ganaron " + over.winner().name())
            .orElseGet(() -> state.error().orElse("Turno: " + state.activeTeam().name())));
  }

  private StackPane square(Position position, Piece piece) {
    Rectangle background = new Rectangle(SQUARE, SQUARE);
    background.setFill(
        (position.x() + position.y()) % 2 == 0 ? Color.web("#EEEED2") : Color.web("#769656"));
    StackPane cell = new StackPane(background);
    if (position.equals(selected)) {
      background.setStroke(Color.web("#F6C945"));
      background.setStrokeWidth(5);
    } else if (selected != null && engine.legalDestinations(selected).contains(position)) {
      background.setStroke(Color.web("#4CAF50"));
      background.setStrokeWidth(4);
    }
    if (piece != null) {
      Circle checker =
          new Circle(
              SQUARE * .36,
              piece.team().equals(edu.austral.dissis.chess.engine.checkers.CheckersTeams.WHITE)
                  ? Color.WHITE
                  : Color.BLACK);
      checker.setStroke(Color.DARKGRAY);
      cell.getChildren().add(checker);
      if (piece.type() == CheckersPieceType.KING) {
        Text crown = new Text("D");
        crown.setFill(
            piece.team().equals(edu.austral.dissis.chess.engine.checkers.CheckersTeams.WHITE)
                ? Color.BLACK
                : Color.WHITE);
        crown.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        cell.getChildren().add(crown);
      }
    }
    cell.setOnMouseClicked(event -> click(position));
    return cell;
  }

  private void click(Position position) {
    if (selected == null) {
      if (!engine.legalDestinations(position).isEmpty()) {
        selected = position;
      }
    } else if (position.equals(selected)) {
      selected = null;
    } else if (engine.legalDestinations(selected).contains(position)) {
      Position from = selected;
      selected = null;
      render(engine.move(from, position));
      return;
    } else if (!engine.legalDestinations(position).isEmpty()) {
      selected = position;
    } else {
      selected = null;
    }
    render(engine.state());
  }
}
