package sds.enums;

public enum Priority {
    LOW, MEDIUM, HIGH;
    
    public String label() {
        return switch (this) {
            case HIGH   -> "HIGH — 24 hr SLA";
            case MEDIUM -> "MEDIUM — 48 hr SLA";
            case LOW    -> "LOW — 72 hr SLA";
        };
    }

    public int slaHours() {
        return switch (this) { case HIGH -> 24; case MEDIUM -> 48; case LOW -> 72; };
    }
}