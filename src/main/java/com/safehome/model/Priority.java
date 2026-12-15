package com.safehome.model;

/** Priority of a booking. Each constant carries a price multiplier. */
public enum Priority {
    NORMAL("Normal", 1.0),
    URGENT("Urgent (same day)", 1.25),
    EMERGENCY("Emergency (within 2 hrs)", 1.5);

    private final String label;
    private final double multiplier;

    Priority(String label, double multiplier) {
        this.label = label;
        this.multiplier = multiplier;
    }

    public String getLabel()      { return label; }
    public double getMultiplier() { return multiplier; }

    public static Priority fromString(String value) {
        if (value == null) return NORMAL;
        for (Priority p : values()) {
            if (p.name().equalsIgnoreCase(value.trim())) return p;
        }
        return NORMAL;
    }

    @Override
    public String toString() { return label; }
}
