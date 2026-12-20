package model;

import java.util.Arrays;
import java.util.Random;

public enum VehicleType {
    CAR("Car", 1, 4, 70),
    BUS("Bus", 2, 3, 15),
    TRUCK("Truck", 3, 2, 15);

    private final String label;
    private final int length;
    private final int maxSpeed;
    private final int share;

    VehicleType(String label, int length, int maxSpeed, int share) {
        this.label = label;
        this.length = length;
        this.maxSpeed = maxSpeed;
        this.share = share;
    }

    public String getLabel() {
        return label;
    }

    public int getLength() {
        return length;
    }

    public int getMaxSpeed() {
        return maxSpeed;
    }

    public int getShare() {
        return share;
    }

    public static VehicleType random(Random random) {
        int total = Arrays.stream(values()).mapToInt(VehicleType::getShare).sum();
        int draw = random.nextInt(total);
        for (VehicleType type : values()) {
            draw -= type.share;
            if (draw < 0) {
                return type;
            }
        }
        throw new IllegalStateException("Shares do not add up");
    }
}
