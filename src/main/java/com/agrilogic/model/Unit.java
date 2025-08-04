package com.agrilogic.model;

public enum Unit {
    KG("Kilogram"),
    GRAM("Gram"),
    QUINTAL("Quintal"),
    TON("Ton"),
    PIECE("Piece"),
    DOZEN("Dozen"),
    LITER("Liter"),
    ML("Milliliter"),
    BUNCH("Bunch"),
    BASKET("Basket"),
    BOX("Box"),
    BAG("Bag");

    private final String displayName;

    Unit(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}