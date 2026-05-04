package org.otp.service;

import jakarta.mail.*;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.otp.exception.DeliveryOtpCodeException;
import org.otp.model.OtpCode;
import org.otp.util.ConfigUtils;
import org.springframework.stereotype.Service;

import java.util.Properties;

@Slf4j
@Service
public class EmailNotificationService {

    private String username;
    private String password;
    private String fromEmail;
    private Session session;

    public EmailNotificationService() {
        log.debug("Инициализация EmailNotificationService");
        Properties config = ConfigUtils.loadConfig("email.properties");
        this.username = config.getProperty("email.username");
        this.password = config.getProperty("email.password");
        this.fromEmail = config.getProperty("email.from");
        this.session = Session.getInstance(config, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
        log.info("Email сервис инициализирован, отправитель: {}", fromEmail);
    }

    public void sendCode(String toEmail, OtpCode otpCode) {
        log.info("Отправка OTP кода на email: {}", toEmail);
        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail));
            message.setRecipient(Message.RecipientType.TO, new InternetAddress(toEmail));
            message.setSubject("Your OTP Code");
            message.setText("Your verification code is: " + otpCode.getCode());

            Transport.send(message);
            log.info("Email успешно отправлен на {}", toEmail);
        } catch (MessagingException e) {
            log.error("Ошибка при отправке email на {}: {}", toEmail, e.getMessage());
            throw new DeliveryOtpCodeException.ErrorSendOtpCode("Ошибка при отпраке по Email");

        }
    }
}
