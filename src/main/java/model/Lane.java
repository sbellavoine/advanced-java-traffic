package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// A lane of the road, seen as a row of cells.
public class Lane {

    private static final int CROSSING_SIZE = 2;

    private final Road road;
    private final int length;
    private final int crossingStart;
    private final Cell start;
    private final int stepCol;
    private final int stepRow;
    private final List<Vehicle> vehicles = new ArrayList<>();

    public Lane(Road road, int length, int crossingStart, Cell start, int stepCol, int stepRow) {
        this.road = road;
        this.length = length;
        this.crossingStart = crossingStart;
        this.start = start;
        this.stepCol = stepCol;
        this.stepRow = stepRow;
    }

    public Road getRoad() {
        return road;
    }

    public int getLength() {
        return length;
    }

    public int getStopIndex() {
        return crossingStart - 1;
    }

    public List<Vehicle> getVehicles() {
        return List.copyOf(vehicles);
    }

    public Cell cellAt(int index) {
        return new Cell(start.col() + index * stepCol, start.row() + index * stepRow);
    }

    public Cell getLightCell() {
        Cell stop = cellAt(getStopIndex());
        return new Cell(stop.col() - stepRow, stop.row() + stepCol);
    }

    public boolean hasVehicleInCrossing() {
        return vehicles.stream().anyMatch(v ->
                v.getBack() < crossingStart + CROSSING_SIZE && v.getFront() >= crossingStart);
    }

    public boolean tryAdd(Vehicle vehicle) {
        boolean firstCellFree = vehicles.isEmpty() || vehicles.get(vehicles.size() - 1).getBack() > 0;
        if (firstCellFree) {
            vehicles.add(vehicle);
        }
        return firstCellFree;
    }

    public List<Vehicle> moveVehicles(boolean mayEnterCrossing, Random random) {
        Vehicle ahead = null;
        for (Vehicle vehicle : vehicles) {
            int freeCells = Integer.MAX_VALUE;
            if (ahead != null) {
                freeCells = ahead.getBack() - vehicle.getFront() - 1;
            }
            if (!mayEnterCrossing && vehicle.getFront() <= getStopIndex()) {
                freeCells = Math.min(freeCells, getStopIndex() - vehicle.getFront());
            }
            vehicle.drive(freeCells, random);
            ahead = vehicle;
        }

        List<Vehicle> gone = vehicles.stream()
                .filter(v -> v.getBack() >= length)
                .toList();
        vehicles.removeAll(gone);
        return gone;
    }
}
