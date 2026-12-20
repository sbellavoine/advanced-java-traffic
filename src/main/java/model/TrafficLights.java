package model;

public class TrafficLights {

    private Phase phase = Phase.HORIZONTAL_GREEN;
    private int turnsInPhase;

    public void advance() {
        if (turnsInPhase == phase.getDuration()) {
            phase = phase.next();
            turnsInPhase = 0;
        }
        turnsInPhase++;
    }

    public LightColor colorFor(Road road) {
        return phase.colorFor(road);
    }

    public Phase getPhase() {
        return phase;
    }
}
