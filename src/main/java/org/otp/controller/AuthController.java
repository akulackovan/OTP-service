package org.otp.controller;

import lombok.extern.slf4j.Slf4j;
import org.otp.dto.request.AuthRequest;
import org.otp.dto.request.RegistrationRequest;
import org.otp.dto.response.AuthResponse;
import org.otp.dto.response.InfoUserResponse;
import org.otp.model.User;
import org.otp.security.JwtTokenProvider;
import org.otp.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        log.info("Попытка входа пользователя: {}", request.getLogin());
        User user = authService.login(request);
        String token = jwtTokenProvider.generateToken(user);
        log.info("Успешная авторизация: {}", request.getLogin());
        return ResponseEntity.ok()
                .header("Authorization", "Bearer " + token)
                .body(new AuthResponse(token, "Успешный вход"));
    }


    @PostMapping("/register")
    public ResponseEntity<InfoUserResponse> register(@RequestBody RegistrationRequest request) {
        log.info("Попытка регистрации пользователя: {}", request.getLogin());
        InfoUserResponse response = authService.registration(request);
        log.info("Успешная регистрации пользователя: {}", request.getLogin());
        return ResponseEntity.ok(response);
    }

}
