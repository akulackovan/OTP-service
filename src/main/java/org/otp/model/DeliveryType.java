package org.otp.model;

public enum DeliveryType {

    EMAIL("EMAIL"),
    SMS("SMS"),
    TELEGRAM("TELEGRAM"),
    FILE("FILE");

    private final String type;

    DeliveryType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }
}
