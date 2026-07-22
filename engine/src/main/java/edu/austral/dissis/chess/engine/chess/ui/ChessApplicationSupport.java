package edu.austral.dissis.chess.engine.chess.ui;

import edu.austral.dissis.chess.engine.chess.variants.ChessVariant;
import edu.austral.dissis.chess.gui.CachedImageResolver;
import edu.austral.dissis.chess.gui.DefaultImageResolver;
import edu.austral.dissis.chess.gui.GameView;
import edu.austral.dissis.chess.gui.GameViewFactory;
import edu.austral.dissis.chess.gui.ImageResolver;
import javafx.scene.Scene;
import javafx.stage.Stage;

public final class ChessApplicationSupport {
  private ChessApplicationSupport() {}

  public static void start(Stage stage, ChessVariant variant) {
    start(stage, new ChessUiEngine(variant), variant.displayName());
  }

  public static void start(Stage stage, ChessUiController engine, String title) {
    ImageResolver imageResolver = new CachedImageResolver(new DefaultImageResolver());
    GameView view = GameViewFactory.INSTANCE.create(imageResolver);
    engine
        .process(view.inputEvents())
        .subscribe(
            view::applyState,
            error -> {
              System.err.println(
                  "[chess] Stream Rx cortado por error; no se procesan más jugadas:");
              error.printStackTrace();
            });
    stage.setTitle(title);
    stage.setScene(new Scene(view.pane()));
    stage.show();
    new BoardHighlighter(engine).install(view.pane());
  }
}
