package org.otp.service;

import lombok.extern.slf4j.Slf4j;
import org.otp.exception.DeliveryOtpCodeException;
import org.otp.model.OtpCode;
import org.otp.util.ConfigUtils;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Properties;

@Slf4j
@Service
public class FileNotificationService {
    private String fileName;

    public FileNotificationService() {
        log.debug("Инициализация FileNotificationService");
        Properties config = ConfigUtils.loadConfig("file.properties");
        this.fileName = config.getProperty("file.name");
        log.debug("Имя файла для OTP кодов: {}", fileName);
        try {
            Path path = Paths.get(fileName);
            Path parentDir = path.getParent();
            if (parentDir != null && !Files.exists(parentDir)) {
                Files.createDirectories(parentDir);
                log.info("Созданы директории: {}", parentDir);
            }
            if (!Files.exists(path)) {
                Files.createFile(path);
                log.info("Создан файл для OTP кодов: {}", fileName);
            }
        }
        catch (IOException e) {
            log.error("Не удалось создать файл: {}", fileName, e);
            throw new DeliveryOtpCodeException.ErrorSendOtpCode("Не удалось создать файл для записи OTP-кодов");
        }
    }

    public void sendCode(OtpCode otpCode) {
        log.debug("Запись OTP кода в файл: userId={}, code={}", otpCode.getUserId(), otpCode.getCode());
        try (FileWriter writer = new FileWriter(fileName, true)) {
            String record = String.format("[%s] USER_ID: %d | CODE: %s | CREATED: %s | EXPIRES: %s%n",
                    LocalDateTime.now(),
                    otpCode.getUserId(),
                    otpCode.getCode(),
                    otpCode.getCreatedAt(),
                    otpCode.getExpiresAt()
            );
            writer.write(record);
            writer.flush();
            log.info("OTP код записан в файл: userId={}, file={}", otpCode.getUserId(), fileName);
        }
        catch (IOException e) {
            log.error("Не удалось записать OTP код в файл: userId={}", otpCode.getUserId(), e);
            throw new DeliveryOtpCodeException.ErrorSendOtpCode("Не удалось записать OTP код в файл");
        }
    }
}
