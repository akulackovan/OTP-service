package org.otp.controller;

import lombok.extern.slf4j.Slf4j;
import org.otp.dto.request.OtpConfigRequest;
import org.otp.dto.response.InfoUserResponse;
import org.otp.model.OtpConfig;
import org.otp.model.User;
import org.otp.service.AdminService;
import org.otp.service.OtpConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;
    @Autowired
    private OtpConfigService otpConfigService;

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        log.info("Запрос списка всех пользователей");
        List<User> users = adminService.getAllUsers();
        log.debug("Найдено пользователей: {}", users.size());
        return ResponseEntity.ok(users);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<InfoUserResponse> deleteUser(@PathVariable Long id) {
        log.info("Запрос на удаление пользователя: id={}", id);
        adminService.deleteUser(id);
        InfoUserResponse response = new InfoUserResponse("Пользователь удален", id);
        log.info("Пользователь {} удалён", id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/change_otp_config")
    public ResponseEntity<OtpConfig> changeOtpConfig(@RequestBody OtpConfigRequest request) {
        log.info("Изменение конфигурации OTP: codeLength={}, ttlSeconds={}", request.getCodeLength(),
                request.getTtlSeconds());
        OtpConfig otpConfig = otpConfigService.updateConfig(request);
        log.info("Конфигурация OTP обновлена: codeLength={}, ttlSeconds={}", otpConfig.getCodeLength(),
                otpConfig.getTtlSeconds());
        return ResponseEntity.ok(otpConfig);
    }

}
