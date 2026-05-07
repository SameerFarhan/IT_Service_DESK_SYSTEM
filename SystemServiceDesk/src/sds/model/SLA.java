package sds.model;

import java.io.Serializable;

public class SLA implements Serializable {
    private int resolutionHours;

    public SLA(int hours) {
        this.resolutionHours = hours;
    }

    public boolean isBreached(int timeTaken) {
        return timeTaken > resolutionHours;
    }
}