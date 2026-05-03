package org.otp.model;

public class OtpConfig {
    private Integer id;
    private Integer codeLength;
    private Integer ttlSeconds;

    public OtpConfig() {

    }

    public OtpConfig(Integer codeLength, Integer ttlSeconds) {
        this.id = 1;
        this.codeLength = codeLength;
        this.ttlSeconds = ttlSeconds;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getCodeLength() {
        return codeLength;
    }

    public void setCodeLength(Integer codeLength) {
        this.codeLength = codeLength;
    }

    public Integer getTtlSeconds() {
        return ttlSeconds;
    }

    public void setTtlSeconds(Integer ttlSeconds) {
        this.ttlSeconds = ttlSeconds;
    }
}