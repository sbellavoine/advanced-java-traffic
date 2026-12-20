package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

class IntersectionTest {

    private static final int COLS = 66;
    private static final int ROWS = 45;
    private static final int TURNS = 3000;

    @Test
    void arrivedEqualsPresentPlusExited() {
        Intersection intersection = new Intersection(COLS, ROWS, new Random(1));
        for (int i = 0; i < TURNS; i++) {
            intersection.step();
            assertEquals(intersection.getArrivedCount(),
                    intersection.getPresentCount() + intersection.getExitedCount());
        }
        assertTrue(intersection.getExitedCount() > 0);
    }

    @Test
    void neverTwoVehiclesInTheSameCell() {
        Intersection intersection = new Intersection(COLS, ROWS, new Random(2));
        for (int i = 0; i < TURNS; i++) {
            intersection.step();
            Set<Cell> taken = new HashSet<>();
            for (Lane lane : intersection.getLanes()) {
                for (Vehicle vehicle : lane.getVehicles()) {
                    for (int index = vehicle.getBack(); index <= vehicle.getFront(); index++) {
                        if (index >= 0 && index < lane.getLength()) {
                            assertTrue(taken.add(lane.cellAt(index)), "Two vehicles in " + lane.cellAt(index));
                        }
                    }
                }
            }
        }
    }

    @Test
    void speedStaysInRangeAndVehicleMovesByItsSpeed() {
        Intersection intersection = new Intersection(COLS, ROWS, new Random(3));
        for (int i = 0; i < TURNS; i++) {
            Map<Vehicle, Integer> before = new HashMap<>();
            intersection.getLanes().forEach(lane -> lane.getVehicles().forEach(v -> before.put(v, v.getFront())));
            intersection.step();
            for (Lane lane : intersection.getLanes()) {
                for (Vehicle vehicle : lane.getVehicles()) {
                    assertTrue(vehicle.getSpeed() >= 0 && vehicle.getSpeed() <= vehicle.getType().getMaxSpeed());
                    if (before.containsKey(vehicle)) {
                        assertEquals(before.get(vehicle) + vehicle.getSpeed(), vehicle.getFront());
                    }
                }
            }
        }
    }

    @Test
    void noVehiclePassesItsStopCellWhenItMayNotEnter() {
        Lane lane = new Lane(Road.HORIZONTAL, 40, 20, new Cell(0, 0), 1, 0);
        Random random = new Random(4);
        for (int i = 0; i < 200; i++) {
            lane.tryAdd(new Vehicle(VehicleType.random(random), i));
            lane.moveVehicles(false, random);
        }
        List<Vehicle> vehicles = lane.getVehicles();
        assertTrue(vehicles.size() > 3);
        assertTrue(vehicles.stream().allMatch(v -> v.getFront() <= lane.getStopIndex()));
        assertEquals(lane.getStopIndex(), vehicles.get(0).getFront());
    }

    @Test
    void queueEmptiesOnGreen() {
        Lane lane = new Lane(Road.HORIZONTAL, 40, 20, new Cell(0, 0), 1, 0);
        Random random = new Random(5);
        for (int i = 0; i < 100; i++) {
            lane.tryAdd(new Vehicle(VehicleType.CAR, i));
            lane.moveVehicles(false, random);
        }
        for (int i = 0; i < 100; i++) {
            lane.moveVehicles(true, random);
        }
        assertTrue(lane.getVehicles().isEmpty());
    }

    @Test
    void eachPhaseLastsExactlyItsDurationInTurns() {
        TrafficLights lights = new TrafficLights();
        List<Phase> seen = new ArrayList<>();
        for (int turn = 1; turn <= 61; turn++) {
            lights.advance();
            seen.add(lights.getPhase());
        }

        int[] durations = {24, 3, 3, 24, 3, 3};
        List<Phase> expected = new ArrayList<>();
        for (int k = 0; k < durations.length; k++) {
            for (int i = 0; i < durations[k]; i++) {
                expected.add(Phase.values()[k]);
            }
        }
        expected.add(Phase.HORIZONTAL_GREEN);

        assertEquals(expected, seen);
        assertEquals(LightColor.GREEN, Phase.HORIZONTAL_GREEN.colorFor(Road.HORIZONTAL));
        assertEquals(LightColor.RED, Phase.HORIZONTAL_GREEN.colorFor(Road.VERTICAL));
    }
}
