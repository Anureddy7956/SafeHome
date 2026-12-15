package com.safehome.model;

/**
 * Smart device categories. The "level" of each device means something different
 * (brightness, fan speed, temperature...), so the enum stores min, max and unit.
 */
public enum DeviceType {
    LIGHT("Smart Light", "Brightness", 0, 100, "%", "&#128161;"),
    FAN("Ceiling Fan", "Speed", 1, 5, "", "&#127744;"),
    AC("Air Conditioner", "Temperature", 16, 30, "&deg;C", "&#10052;"),
    DOOR_LOCK("Door Lock", "", 0, 0, "", "&#128274;"),
    CAMERA("Security Camera", "", 0, 0, "", "&#128249;"),
    GEYSER("Water Heater", "Temperature", 30, 75, "&deg;C", "&#128703;"),
    PLUG("Smart Plug", "", 0, 0, "", "&#128268;");

    private final String label;
    private final String levelName;
    private final int min;
    private final int max;
    private final String unit;
    private final String icon;

    DeviceType(String label, String levelName, int min, int max, String unit, String icon) {
        this.label = label;
        this.levelName = levelName;
        this.min = min;
        this.max = max;
        this.unit = unit;
        this.icon = icon;
    }

    public String getLabel()     { return label; }
    public String getLevelName() { return levelName; }
    public int getMin()          { return min; }
    public int getMax()          { return max; }
    public String getUnit()      { return unit; }
    public String getIcon()      { return icon; }

    /** True when the device has an adjustable level (slider). */
    public boolean hasLevel()    { return max > min; }

    /** Keeps a level inside the valid range for this device type. */
    public int clamp(int level) {
        if (!hasLevel()) return 0;
        return Math.max(min, Math.min(max, level));
    }

    /** Text shown when the device is on/off (a door lock is "Locked", not "On"). */
    public String stateText(boolean on) {
        if (this == DOOR_LOCK) return on ? "Locked" : "Unlocked";
        if (this == CAMERA)    return on ? "Recording" : "Off";
        return on ? "On" : "Off";
    }

    public static DeviceType fromString(String value) {
        if (value == null) return null;
        for (DeviceType t : values()) {
            if (t.name().equalsIgnoreCase(value.trim())) return t;
        }
        return null;
    }

    @Override
    public String toString() { return label; }
}
