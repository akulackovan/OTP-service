package org.otp.service;

import com.sun.jdi.request.DuplicateRequestException;
import lombok.extern.slf4j.Slf4j;
import org.jsmpp.bean.*;
import org.jsmpp.session.BindParameter;
import org.jsmpp.session.SMPPSession;
import org.otp.exception.DeliveryOtpCodeException;
import org.otp.model.OtpCode;
import org.otp.util.ConfigUtils;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Properties;

@Slf4j
@Service
public class SmppNotificationService {

    private String host;
    private Integer port;
    private String systemType;
    private String sourceAddr;
    private String systemId;
    private String password;

    public SmppNotificationService() {
        log.debug("Инициализация SmppNotificationService");
        Properties config = ConfigUtils.loadConfig("sms.properties");
        this.host = config.getProperty("smpp.host");
        this.port = Integer.valueOf(config.getProperty("smpp.port"));
        this.systemType = config.getProperty("smpp.system_type");
        this.sourceAddr = config.getProperty("smpp.source_addr");
        this.password = config.getProperty("smpp.password");
        this.systemId = config.getProperty("smpp.system_id");
        log.debug("SMPP сервис инициализирован: host={}, port={}", host, port);
    }

    public void sendCode(String destination, OtpCode otpCode) {
        log.info("Отправка SMS на номер: {}", destination);
        SMPPSession session = new SMPPSession();

        try {
            BindParameter bindParameter = new BindParameter(
                    BindType.BIND_TX,
                    this.systemId,
                    this.password,
                    this.systemType,
                    TypeOfNumber.UNKNOWN,
                    NumberingPlanIndicator.UNKNOWN,
                    this.sourceAddr
            );

            session.connectAndBind(this.host, this.port, bindParameter);

            session.submitShortMessage(
                    systemType,
                    TypeOfNumber.UNKNOWN,
                    NumberingPlanIndicator.UNKNOWN,
                    this.sourceAddr,
                    TypeOfNumber.UNKNOWN,
                    NumberingPlanIndicator.UNKNOWN,
                    destination,
                    new ESMClass(),
                    (byte) 0,
                    (byte) 1,
                    null,
                    null,
                    new RegisteredDelivery(SMSCDeliveryReceipt.DEFAULT),
                    (byte) 0,
                    new GeneralDataCoding(Alphabet.ALPHA_DEFAULT),
                    (byte) 0,
                    ("Your code: " + otpCode.getCode()).getBytes(StandardCharsets.UTF_8)
            );
            log.info("SMS успешно отправлена на номер: {}", destination);

        } catch (Exception e) {
            log.warn("Ошибка при отправке SMS на номер {}: {}", destination, e.getMessage(), e);
            throw new DeliveryOtpCodeException.ErrorSendOtpCode("Ошибка при отправке SMS");
        } finally {
            session.unbindAndClose();
            log.debug("SMPP соединение закрыто");
        }
    }
}
