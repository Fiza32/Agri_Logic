package com.agrilogic.model;

public enum ProductCategory {
    VEGETABLES("Vegetables"),
    FRUITS("Fruits"),
    GRAINS("Grains"),
    PULSES("Pulses"),
    HERBS("Herbs"),
    SPICES("Spices"),
    FLOWERS("Flowers"),
    DAIRY("Dairy"),
    EGGS("Eggs"),
    HONEY("Honey"),
    NUTS("Nuts"),
    SEEDS("Seeds"),
    OTHER("Other");

    private final String displayName;

    ProductCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}