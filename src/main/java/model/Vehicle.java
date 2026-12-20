package model;

import java.util.Random;

public class Vehicle {

    private static final double BRAKE_PROBABILITY = 0.20;

    private final VehicleType type;
    private final int arrivalTurn;
    private int front;
    private int speed;

    public Vehicle(VehicleType type, int arrivalTurn) {
        this.type = type;
        this.arrivalTurn = arrivalTurn;
    }

    public void drive(int freeCells, Random random) {
        if (speed < type.getMaxSpeed()) {
            speed++;
        }
        if (speed > freeCells) {
            speed = freeCells;
        }
        if (speed > 0 && random.nextDouble() < BRAKE_PROBABILITY) {
            speed--;
        }
        front += speed;
    }

    public int getBack() {
        return front - type.getLength() + 1;
    }

    public boolean occupies(int index) {
        return index >= getBack() && index <= front;
    }

    public VehicleType getType() {
        return type;
    }

    public int getArrivalTurn() {
        return arrivalTurn;
    }

    public int getFront() {
        return front;
    }

    public int getSpeed() {
        return speed;
    }

    public boolean isStopped() {
        return speed == 0;
    }
}
