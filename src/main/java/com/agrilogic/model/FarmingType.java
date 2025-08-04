package com.agrilogic.model;

public enum FarmingType {
    ORGANIC("Organic"),
    CONVENTIONAL("Conventional"),
    HYDROPONIC("Hydroponic"),
    VERTICAL("Vertical Farming"),
    GREENHOUSE("Greenhouse"),
    MIXED("Mixed Farming");

    private final String displayName;

    FarmingType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}