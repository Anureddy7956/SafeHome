package com.safehome.model;

/**
 * Enumeration with constructor, fields and methods (Advanced Java concept: Enumerations).
 */
public enum ServiceType {
    ELECTRICAL("Electrical Repair", "Wiring, switches, MCB and fan/light fitting", 499, "&#9889;"),
    PLUMBING("Plumbing", "Leak fixing, taps, pipes and bathroom fittings", 399, "&#128703;"),
    CCTV_SECURITY("CCTV & Security", "Camera installation, DVR setup and alarm systems", 1499, "&#128249;"),
    SMART_LOCK("Smart Lock Setup", "Digital door locks, video door bells and access control", 999, "&#128274;"),
    AC_SERVICE("AC Service", "AC cleaning, gas refill and repair", 799, "&#10052;"),
    APPLIANCE_REPAIR("Appliance Repair", "Washing machine, fridge, microwave and geyser", 599, "&#128295;"),
    HOME_AUTOMATION("Smart Home Setup", "Smart lights, plugs, hubs and voice assistant setup", 1999, "&#127968;"),
    DEEP_CLEANING("Deep Cleaning", "Full home, kitchen and bathroom deep cleaning", 1299, "&#129529;"),
    PEST_CONTROL("Pest Control", "Cockroach, termite and mosquito treatment", 899, "&#128028;");

    private final String label;
    private final String description;
    private final double basePrice;
    private final String icon;

    ServiceType(String label, String description, double basePrice, String icon) {
        this.label = label;
        this.description = description;
        this.basePrice = basePrice;
        this.icon = icon;
    }

    public String getLabel()       { return label; }
    public String getDescription() { return description; }
    public double getBasePrice()   { return basePrice; }
    /** HTML entity for the icon (used only on web pages). */
    public String getIcon()        { return icon; }

    /** Safe conversion from a request parameter (returns null when invalid). */
    public static ServiceType fromString(String value) {
        if (value == null) return null;
        for (ServiceType t : values()) {
            if (t.name().equalsIgnoreCase(value.trim())) return t;
        }
        return null;
    }

    @Override
    public String toString() { return label; }
}
