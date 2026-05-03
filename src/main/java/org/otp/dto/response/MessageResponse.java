package org.otp.dto.response;

public class MessageResponse {
    private String message;
    private long timestamp;

    public MessageResponse(String message) {
        this.message = message;
        this.timestamp = System.currentTimeMillis();
    }

    public String getMessage() { return message; }
    public long getTimestamp() { return timestamp; }
}
