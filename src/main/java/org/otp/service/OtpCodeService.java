package org.otp.service;

import lombok.extern.slf4j.Slf4j;
import org.otp.dao.OtpCodeDao;
import org.otp.dao.OtpConfigDao;
import org.otp.dao.UserDao;
import org.otp.dto.request.OtpCodeRequest;
import org.otp.exception.DeliveryOtpCodeException;
import org.otp.exception.OtpCodeException;
import org.otp.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

@Slf4j
@Service
public class OtpCodeService {
    @Autowired
    private OtpConfigDao otpConfigDao;
    @Autowired
    private UserDao userDao;
    @Autowired
    private OtpCodeDao otpCodeDao;
    @Autowired
    private EmailNotificationService emailNotificationService;
    @Autowired
    private FileNotificationService fileNotificationService;
    @Autowired
    private SmppNotificationService smppNotificationService;
    @Autowired
    private TelegramNotificationService telegramNotificationService;

    private final SecureRandom random = new SecureRandom();

    public void sendOtpCode(OtpCodeRequest request, Long userId)
    {
        log.info("Отправка OTP кода пользователю {} методом {} для операции {}", userId, request.getDeliveryType(), request.getOperation());
        if (request.getOperation() == null || request.getOperation().trim().isEmpty()) {
            throw new OtpCodeException.NullOperationOtpCode();
        }

        DeliveryType deliveryType;
        try {
            deliveryType = DeliveryType.valueOf(request.getDeliveryType().toUpperCase());
        } catch (IllegalArgumentException e) {
            log.warn("Тип отправки не реализован {}", request.getDeliveryType());
            throw new DeliveryOtpCodeException.WrongTypeDelivery();
        }
        User user = userDao.findUserById(userId);
        OtpConfig otpConfig = otpConfigDao.getConfig();
        OtpCode otpCode = new OtpCode(userId, generateOtpCode(), request.getOperation(),
                OtpStatusType.ACTIVE, otpConfig.getTtlSeconds());

        switch (deliveryType){
            case SMS -> {
                otpCodeDao.save(otpCode);
                smppNotificationService.sendCode(user.getPhone(), otpCode);
            }
            case EMAIL -> {
                otpCodeDao.save(otpCode);
                emailNotificationService.sendCode(user.getEmail(), otpCode);
            }
            case TELEGRAM -> {
                otpCodeDao.save(otpCode);
                telegramNotificationService.sendCode(user, otpCode);
            }
            case FILE -> {
                otpCodeDao.save(otpCode);
                fileNotificationService.sendCode(otpCode);
            }
            default -> {
                log.warn("Тип отправки не реализован {}", deliveryType);
                throw new DeliveryOtpCodeException.WrongTypeDelivery();
            }
        }
        log.info("OTP код успешно отправлен пользователю {}", userId);
    }

    public void validation(Long userId, String code, String operation)
    {
        if (code == null || code.trim().isEmpty()) {
            throw new OtpCodeException.EmptyOtpCode();
        }
        if (operation == null || operation.trim().isEmpty()) {
            throw new OtpCodeException.NullOperationOtpCode();
        }
        OtpCode otpCode = otpCodeDao.getLastOtpCodeByUser(userId, operation);
        if (otpCode == null || !otpCode.getCode().equals(code)) {
            log.warn("OTP код невалиден: userId={}, code={}", userId, code);
            throw new OtpCodeException.InvalidOtpCode();
        }
        if (otpCode.getExpiresAt().isBefore(LocalDateTime.now())) {
            log.warn("OTP код просрочен: userId={}, code={}", userId, code);
            otpCodeDao.setExpiredOtpCode(otpCode.getId());
            throw new OtpCodeException.InvalidOtpCode();
        }
        otpCodeDao.setUsedOtpCode(otpCode.getId());
        log.info("OTP прошел проверку: userId={}, code={}", userId, code);
    }


    private String generateOtpCode()
    {
        int codeLength = otpConfigDao.getConfig().getCodeLength();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < codeLength; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }


}
