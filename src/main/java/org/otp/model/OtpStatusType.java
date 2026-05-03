package org.otp.model;

public enum OtpStatusType {

    ACTIVE("ACTIVE"),
    USED("USED"),
    EXPIRED("EXPIRED");

    private final String status;

    OtpStatusType(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
