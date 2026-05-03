package org.otp.model;


public class User {
    private Long id;
    private String login;
    private String passwordHash;
    private RolesType userRole;
    private String email;
    private String phone;
    private String telegram;
    private String telegramChatId;

    public User() {
    }

    public User(Long id, String login, String passwordHash, RolesType userRole, String email, String phone, String telegram, String telegramChatId) {
        this.id = id;
        this.login = login;
        this.passwordHash = passwordHash;
        this.userRole = userRole;
        this.email = email;
        this.phone = phone;
        this.telegram = telegram;
        this.telegramChatId = telegramChatId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public RolesType getUserRole() {
        return userRole;
    }

    public void setUserRole(RolesType userRole) {
        this.userRole = userRole;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getTelegram() {
        return telegram;
    }

    public void setTelegram(String telegram) {
        this.telegram = telegram;
    }

    public String getTelegramChatId() {
        return telegramChatId;
    }

    public void setTelegramChatId(String telegramChatId) {
        this.telegramChatId = telegramChatId;
    }

}
