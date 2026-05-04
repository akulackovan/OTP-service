package org.otp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.otp.dto.request.OtpCodeRequest;
import org.otp.dto.request.OtpVerifyRequest;
import org.otp.dto.response.MessageResponse;
import org.otp.service.OtpCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/otp")
public class OtpControl {

    @Autowired
    private OtpCodeService otpCodeService;


    @PostMapping("/send_otp")
    public ResponseEntity<MessageResponse> sendOtp(@RequestBody OtpCodeRequest request,
                                                   HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        log.info("Запрос на отправку OTP кода: userId={}, deliveryType={}, operation={}",
                userId, request.getDeliveryType(), request.getOperation());
        otpCodeService.sendOtpCode(request, userId);
        log.info("OTP код отправлен пользователю: userId={}", userId);
        MessageResponse response = new MessageResponse("Выполнена отправка кода");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/check_otp_code")
    public ResponseEntity<MessageResponse> checkOtp(@RequestBody OtpVerifyRequest request,
                                                    HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        log.info("Проверка OTP кода: userId={}, code={}, operation={}", userId, request.getCode(),
                request.getOperation());
        otpCodeService.validation(userId, request.getCode(), request.getOperation());
        MessageResponse response = new MessageResponse("Валидация пройдена");
        log.info("OTP код успешно подтверждён: userId={}", userId);
        return ResponseEntity.ok(response);
    }


}
