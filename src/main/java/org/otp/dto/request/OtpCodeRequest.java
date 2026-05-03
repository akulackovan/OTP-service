package org.otp.dto.request;

public class OtpCodeRequest {
    private String deliveryType;
    private String operation;


    public String getDeliveryType() {
        return deliveryType;
    }

    public String getOperation() {
        return operation;
    }

    public void setDeliveryType(String deliveryType) {
        this.deliveryType = deliveryType;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }
}
