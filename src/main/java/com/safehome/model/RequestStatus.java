package com.safehome.model;

/** Life cycle of a service request. */
public enum RequestStatus {
    PENDING("Pending", "badge-pending"),
    ASSIGNED("Assigned", "badge-assigned"),
    IN_PROGRESS("In Progress", "badge-progress"),
    COMPLETED("Completed", "badge-done"),
    CANCELLED("Cancelled", "badge-cancelled");

    private final String label;
    private final String cssClass;

    RequestStatus(String label, String cssClass) {
        this.label = label;
        this.cssClass = cssClass;
    }

    public String getLabel()    { return label; }
    public String getCssClass() { return cssClass; }

    /** A request can be cancelled by the customer only before work starts. */
    public boolean isCancellable() {
        return this == PENDING || this == ASSIGNED;
    }

    public static RequestStatus fromString(String value) {
        if (value == null) return null;
        for (RequestStatus s : values()) {
            if (s.name().equalsIgnoreCase(value.trim())) return s;
        }
        return null;
    }

    @Override
    public String toString() { return label; }
}
