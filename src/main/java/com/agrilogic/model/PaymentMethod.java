package com.agrilogic.model;

public enum PaymentMethod {
    CASH_ON_DELIVERY("Cash on Delivery"),
    UPI("UPI"),
    NET_BANKING("Net Banking"),
    DEBIT_CARD("Debit Card"),
    CREDIT_CARD("Credit Card"),
    WALLET("Digital Wallet"),
    BANK_TRANSFER("Bank Transfer"),
    CREDIT("Credit Payment");

    private final String displayName;

    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}