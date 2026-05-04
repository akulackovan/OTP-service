package org.otp.dao;

import org.otp.model.OtpCode;

public interface OtpCodeDao {
    void save(OtpCode otpCode);

    void updateExpiredStatus();

    OtpCode getLastOtpCodeByUser(Long userId, String operation);

    void setExpiredOtpCode(Long id);

    void setUsedOtpCode(Long id);
}
