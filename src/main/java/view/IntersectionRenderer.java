package view;

import java.util.Map;

import model.Cell;
import model.Intersection;
import model.Lane;
import model.LightColor;
import model.Vehicle;
import model.VehicleType;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class IntersectionRenderer {

    private static final Color GRASS = Color.rgb(40, 70, 40);
    private static final Color ASPHALT = Color.rgb(60, 60, 65);
    private static final Color STOP_LINE = Color.WHITE;
    private static final double MARGIN = 3;

    private static final Map<VehicleType, Color> VEHICLE_COLORS = Map.of(
            VehicleType.CAR, Color.rgb(70, 140, 230),
            VehicleType.BUS, Color.rgb(240, 200, 40),
            VehicleType.TRUCK, Color.rgb(200, 90, 200));

    private static final Map<LightColor, Color> LIGHT_COLORS = Map.of(
            LightColor.GREEN, Color.rgb(40, 220, 70),
            LightColor.ORANGE, Color.rgb(250, 150, 20),
            LightColor.RED, Color.rgb(230, 40, 40));

    private final GraphicsContext graphics;
    private final int cellSize;

    public IntersectionRenderer(GraphicsContext graphics, int cellSize) {
        this.graphics = graphics;
        this.cellSize = cellSize;
    }

    public static Color colorOf(VehicleType type) {
        return VEHICLE_COLORS.get(type);
    }

    public void draw(Intersection intersection) {
        graphics.setFill(GRASS);
        graphics.fillRect(0, 0, intersection.getCols() * cellSize, intersection.getRows() * cellSize);

        for (Lane lane : intersection.getLanes()) {
            drawLane(lane);
        }
        for (Lane lane : intersection.getLanes()) {
            drawLight(lane, intersection.colorFor(lane.getRoad()));
            lane.getVehicles().forEach(vehicle -> drawVehicle(lane, vehicle));
        }
    }

    private void drawLane(Lane lane) {
        graphics.setFill(ASPHALT);
        for (int i = 0; i < lane.getLength(); i++) {
            Cell cell = lane.cellAt(i);
            graphics.fillRect(cell.col() * cellSize, cell.row() * cellSize, cellSize, cellSize);
        }
        Cell stop = lane.cellAt(lane.getStopIndex());
        Cell next = lane.cellAt(lane.getStopIndex() + 1);
        double x = (stop.col() + next.col() + 1) * cellSize / 2.0;
        double y = (stop.row() + next.row() + 1) * cellSize / 2.0;
        graphics.setStroke(STOP_LINE);
        graphics.setLineWidth(2);
        if (stop.row() == next.row()) {
            graphics.strokeLine(x, stop.row() * cellSize, x, (stop.row() + 1) * cellSize);
        } else {
            graphics.strokeLine(stop.col() * cellSize, y, (stop.col() + 1) * cellSize, y);
        }
    }

    private void drawLight(Lane lane, LightColor color) {
        Cell cell = lane.getLightCell();
        graphics.setFill(Color.BLACK);
        graphics.fillRect(cell.col() * cellSize + 2, cell.row() * cellSize + 2, cellSize - 4, cellSize - 4);
        graphics.setFill(LIGHT_COLORS.get(color));
        graphics.fillOval(cell.col() * cellSize + 5, cell.row() * cellSize + 5, cellSize - 10, cellSize - 10);
    }

    private void drawVehicle(Lane lane, Vehicle vehicle) {
        int first = Math.max(vehicle.getBack(), 0);
        int last = Math.min(vehicle.getFront(), lane.getLength() - 1);
        if (first > last) {
            return;
        }
        Cell a = lane.cellAt(first);
        Cell b = lane.cellAt(last);
        double x = Math.min(a.col(), b.col()) * cellSize + MARGIN;
        double y = Math.min(a.row(), b.row()) * cellSize + MARGIN;
        double w = (Math.abs(a.col() - b.col()) + 1) * cellSize - 2 * MARGIN;
        double h = (Math.abs(a.row() - b.row()) + 1) * cellSize - 2 * MARGIN;
        graphics.setFill(colorOf(vehicle.getType()));
        graphics.fillRoundRect(x, y, w, h, 6, 6);
    }
}
