package model;

// A phase of the traffic lights.
public enum Phase {
    HORIZONTAL_GREEN(24, LightColor.GREEN, LightColor.RED),
    HORIZONTAL_ORANGE(3, LightColor.ORANGE, LightColor.RED),
    ALL_RED_AFTER_HORIZONTAL(3, LightColor.RED, LightColor.RED),
    VERTICAL_GREEN(24, LightColor.RED, LightColor.GREEN),
    VERTICAL_ORANGE(3, LightColor.RED, LightColor.ORANGE),
    ALL_RED_AFTER_VERTICAL(3, LightColor.RED, LightColor.RED);

    private final int duration;
    private final LightColor horizontal;
    private final LightColor vertical;

    Phase(int duration, LightColor horizontal, LightColor vertical) {
        this.duration = duration;
        this.horizontal = horizontal;
        this.vertical = vertical;
    }

    public int getDuration() {
        return duration;
    }

    public LightColor colorFor(Road road) {
        return road == Road.HORIZONTAL ? horizontal : vertical;
    }

    public Phase next() {
        return values()[(ordinal() + 1) % values().length];
    }
}
