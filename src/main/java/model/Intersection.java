package model;

import java.util.List;
import java.util.Random;

public class Intersection {

    private static final double ARRIVAL_PROBABILITY = 0.15;

    private final int cols;
    private final int rows;
    private final List<Lane> lanes;
    private final TrafficLights lights = new TrafficLights();
    private final Random random;

    private int turn;
    private int arrivedCount;
    private int exitedCount;
    private long totalCrossingTurns;
    private boolean paused;

    public Intersection(int cols, int rows, Random random) {
        this.cols = cols;
        this.rows = rows;
        this.random = random;

        int c = cols / 2 - 1;
        int r = rows / 2 - 1;
        Lane east = new Lane(Road.HORIZONTAL, cols, c, new Cell(0, r + 1), 1, 0);
        Lane west = new Lane(Road.HORIZONTAL, cols, cols - c - 2, new Cell(cols - 1, r), -1, 0);
        Lane south = new Lane(Road.VERTICAL, rows, r, new Cell(c, 0), 0, 1);
        Lane north = new Lane(Road.VERTICAL, rows, rows - r - 2, new Cell(c + 1, rows - 1), 0, -1);
        this.lanes = List.of(east, west, south, north);
    }

    public void step() {
        if (paused) {
            return;
        }
        turn++;
        lights.advance();

        for (Lane lane : lanes) {
            boolean mayEnter = lights.colorFor(lane.getRoad()).allowsEntry() && !otherRoadInCrossing(lane.getRoad());
            for (Vehicle vehicle : lane.moveVehicles(mayEnter, random)) {
                exitedCount++;
                totalCrossingTurns += turn - vehicle.getArrivalTurn();
            }
        }

        for (Lane lane : lanes) {
            if (random.nextDouble() < ARRIVAL_PROBABILITY) {
                Vehicle vehicle = new Vehicle(VehicleType.random(random), turn);
                if (lane.tryAdd(vehicle)) {
                    arrivedCount++;
                }
            }
        }
    }

    private boolean otherRoadInCrossing(Road road) {
        return lanes.stream()
                .filter(lane -> lane.getRoad() != road)
                .anyMatch(Lane::hasVehicleInCrossing);
    }

    public void togglePause() {
        paused = !paused;
    }

    public boolean isPaused() {
        return paused;
    }

    public List<Lane> getLanes() {
        return lanes;
    }

    public LightColor colorFor(Road road) {
        return lights.colorFor(road);
    }

    public int getCols() {
        return cols;
    }

    public int getRows() {
        return rows;
    }

    public int getTurn() {
        return turn;
    }

    public int getArrivedCount() {
        return arrivedCount;
    }

    public int getExitedCount() {
        return exitedCount;
    }

    public long getPresentCount() {
        return lanes.stream().mapToLong(lane -> lane.getVehicles().size()).sum();
    }

    public long getStoppedCount() {
        return lanes.stream()
                .flatMap(lane -> lane.getVehicles().stream())
                .filter(Vehicle::isStopped)
                .count();
    }

    public double getAverageCrossingTime() {
        if (exitedCount == 0) {
            return 0;
        }
        return (double) totalCrossingTurns / exitedCount;
    }
}
