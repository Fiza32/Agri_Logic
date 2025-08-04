package com.agrilogic.model;

public enum UserType {
    FARMER("Farmer"),
    BUYER("Buyer"),
    ADMIN("Administrator");

    private final String displayName;

    UserType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}