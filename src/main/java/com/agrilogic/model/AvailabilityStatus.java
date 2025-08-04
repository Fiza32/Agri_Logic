package com.agrilogic.model;

public enum AvailabilityStatus {
    AVAILABLE("Available"),
    OUT_OF_STOCK("Out of Stock"),
    RESERVED("Reserved"),
    SOLD_OUT("Sold Out"),
    EXPIRED("Expired"),
    WITHDRAWN("Withdrawn");

    private final String displayName;

    AvailabilityStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}