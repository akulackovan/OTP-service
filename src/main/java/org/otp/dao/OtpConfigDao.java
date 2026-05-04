package org.otp.dao;

import org.otp.model.OtpConfig;

public interface OtpConfigDao {
    void updateConfig(Integer codeLength, Integer ttlSeconds);

    OtpConfig getConfig();
}
