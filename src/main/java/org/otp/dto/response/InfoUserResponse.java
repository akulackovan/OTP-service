package org.otp.dto.response;

public class InfoUserResponse {

    private String message;
    private Long userId;

    public InfoUserResponse(String message, Long userId) {
        this.message = message;
        this.userId = userId;
    }

    public String getMessage() { return message; }
    public Long getUserId() { return userId; }
}
