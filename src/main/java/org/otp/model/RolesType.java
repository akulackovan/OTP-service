package org.otp.model;

public enum RolesType {

    ADMIN("ADMIN"),
    USER("USER");

    private final String role;

    RolesType(String role) {
        this.role = role;
    }

    public String getRole() {
        return role;
    }
}

