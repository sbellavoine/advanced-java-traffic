package view;

import model.Intersection;
import model.VehicleType;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;

public class InfoPanel extends VBox {

    private final Label turnLabel = createLabel();
    private final Label presentLabel = createLabel();
    private final Label stoppedLabel = createLabel();
    private final Label exitedLabel = createLabel();
    private final Label averageLabel = createLabel();

    public InfoPanel(double width) {
        super(12);
        setPadding(new Insets(20));
        setPrefWidth(width);
        setStyle("-fx-background-color: #1b1b24;");

        Label legendTitle = createLabel();
        legendTitle.setText("Legend");
        getChildren().add(legendTitle);
        for (VehicleType type : VehicleType.values()) {
            getChildren().add(legendLine(type));
        }
        getChildren().addAll(new Label(), turnLabel, presentLabel, stoppedLabel, exitedLabel, averageLabel);
    }

    private static Label createLabel() {
        Label label = new Label();
        label.setTextFill(Color.WHITE);
        label.setFont(Font.font(18));
        return label;
    }

    private HBox legendLine(VehicleType type) {
        Rectangle square = new Rectangle(18 * type.getLength(), 18, IntersectionRenderer.colorOf(type));
        Label label = createLabel();
        label.setText(type.getLabel() + " (max " + type.getMaxSpeed() + " cells/turn)");
        HBox line = new HBox(10, square, label);
        return line;
    }

    public void update(Intersection intersection) {
        turnLabel.setText("Turn: " + intersection.getTurn() + (intersection.isPaused() ? "  (paused)" : ""));
        presentLabel.setText("Vehicles on the road: " + intersection.getPresentCount());
        stoppedLabel.setText("Stopped vehicles: " + intersection.getStoppedCount());
        exitedLabel.setText("Vehicles gone: " + intersection.getExitedCount());
        averageLabel.setText(String.format("Average crossing time: %.1f turns", intersection.getAverageCrossingTime()));
    }
}
