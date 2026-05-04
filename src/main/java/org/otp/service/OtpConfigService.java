package org.otp.service;

import lombok.extern.slf4j.Slf4j;
import org.otp.dao.OtpConfigDao;
import org.otp.dto.request.OtpConfigRequest;
import org.otp.exception.OtpConfigException;
import org.otp.model.OtpConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class OtpConfigService {
    @Autowired
    private OtpConfigDao otpConfigDao;

    @Transactional
    public OtpConfig updateConfig(OtpConfigRequest request) {
        log.info("Запрос на обновление конфигурации OTP: codeLength={}, ttlSeconds={}",
                request.getCodeLength(), request.getTtlSeconds());

        if (request.getCodeLength() != null &&
                (request.getCodeLength() < 4 || request.getCodeLength() > 10)) {
            log.warn("Неверная длина кода: {} (должна быть от 4 до 10)", request.getCodeLength());
            throw new OtpConfigException.InvalidCodeLength();
        }

        if (request.getTtlSeconds() != null &&
                (request.getTtlSeconds() < 30 || request.getTtlSeconds() > 600)) {
            log.warn("Неверный TTL: {} (должен быть от 30 до 600 секунд)", request.getTtlSeconds());
            throw new OtpConfigException.InvalidTtlSeconds();
        }

        if (request.getCodeLength() == null && request.getTtlSeconds() == null) {
            log.warn("Пустой запрос на обновление конфигурации");
            throw new OtpConfigException.ParamsRequestIsNull();
        }

        otpConfigDao.updateConfig(request.getCodeLength(), request.getTtlSeconds());
        OtpConfig updatedConfig = otpConfigDao.getConfig();
        log.info("Конфигурация OTP успешно обновлена: codeLength={}, ttlSeconds={}",
                updatedConfig.getCodeLength(), updatedConfig.getTtlSeconds());
        return updatedConfig;
    }

}
