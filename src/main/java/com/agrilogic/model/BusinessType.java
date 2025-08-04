package com.agrilogic.model;

public enum BusinessType {
    RESTAURANT("Restaurant"),
    HOTEL("Hotel"),
    CATERING("Catering Service"),
    HOUSING_SOCIETY("Housing Society"),
    RETAILER("Small Retailer"),
    WHOLESALER("Wholesaler"),
    FOOD_PROCESSOR("Food Processor"),
    CAFE("Cafe"),
    CLOUD_KITCHEN("Cloud Kitchen"),
    INSTITUTION("Institution"),
    OTHER("Other");

    private final String displayName;

    BusinessType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}