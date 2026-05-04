package org.otp.service;


import lombok.extern.slf4j.Slf4j;
import org.otp.dao.OtpCodeDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class OtpSchedulerService {

    @Autowired
    private OtpCodeDao otpCodeDao;

    @Scheduled(fixedRate = 60000)
    public void updateExpiredOtps() {
        log.info("Запуск обновления просроченных OTP кодов...");
        otpCodeDao.updateExpiredStatus();
        log.info("Обновление завершено");
    }
}
