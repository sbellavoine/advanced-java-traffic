package view;

import java.util.Random;

import model.Intersection;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

public class Main extends Application {

    private static final int CELL_SIZE = 24;
    private static final int PANEL_WIDTH = 320;
    private static final int TURNS_PER_SECOND = 3;

    @Override
    public void start(Stage stage) {
        Rectangle2D bounds = Screen.getPrimary().getBounds();
        int cols = (int) ((bounds.getWidth() - PANEL_WIDTH) / CELL_SIZE);
        int rows = (int) (bounds.getHeight() / CELL_SIZE);

        Intersection intersection = new Intersection(cols, rows, new Random());

        Canvas canvas = new Canvas(cols * CELL_SIZE, rows * CELL_SIZE);
        IntersectionRenderer renderer = new IntersectionRenderer(canvas.getGraphicsContext2D(), CELL_SIZE);
        InfoPanel panel = new InfoPanel(PANEL_WIDTH);

        HBox root = new HBox(canvas, panel);
        Scene scene = new Scene(root, bounds.getWidth(), bounds.getHeight(), Color.BLACK);

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.SPACE) {
                intersection.togglePause();
            } else if (event.getCode() == KeyCode.ESCAPE) {
                Platform.exit();
            }
        });

        renderer.draw(intersection);
        panel.update(intersection);

        Timeline timeline = new Timeline(new KeyFrame(Duration.millis(1000.0 / TURNS_PER_SECOND), event -> {
            intersection.step();
            renderer.draw(intersection);
            panel.update(intersection);
        }));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();

        stage.setTitle("Traffic");
        stage.setScene(scene);
        stage.setFullScreenExitHint("");
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreen(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
