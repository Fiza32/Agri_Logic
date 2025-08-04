package com.agrilogic.model;

public enum DemandRequestStatus {
    OPEN("Open"),
    PARTIALLY_FULFILLED("Partially Fulfilled"),
    FULFILLED("Fulfilled"),
    EXPIRED("Expired"),
    CANCELLED("Cancelled"),
    CLOSED("Closed");

    private final String displayName;

    DemandRequestStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}