package com.agrilogic.model;

public enum DeliveryType {
    PICKUP("Pickup"),
    DELIVERY("Home Delivery"),
    EXPRESS_DELIVERY("Express Delivery"),
    SCHEDULED_DELIVERY("Scheduled Delivery");

    private final String displayName;

    DeliveryType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}