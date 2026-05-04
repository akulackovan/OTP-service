package org.otp.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.otp.dao.UserDao;
import org.otp.dto.response.MessageResponse;
import org.otp.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private UserDao userDao;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        log.debug("Запрос к: {}", path);

        if (path.startsWith("/api/auth/") || path.equals("/")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = extractToken(request);

            if (token == null) {
                log.warn("Отсутствует токен для запроса: {}", path);
                sendError(response, 401, "Отсутствует токен авторизации");
                return;
            }

            if (!jwtTokenProvider.validateToken(token)) {
                log.warn("Токен недействителен: {}", token);
                sendError(response, 401, "Токен недействителен");
                return;
            }

            Long userId = jwtTokenProvider.getUserIdFromToken(token);
            log.debug("Аутентификация пользователя: userId={}", userId);

            User user = userDao.findUserById(userId);
            if (user == null) {
                log.warn("Пользователь не найден: userId={}", userId);
                sendError(response, 401, "Пользователь не найден");
                return;
            }

            if (path.startsWith("/api/admin/")) {
                String role = jwtTokenProvider.getRoleFromToken(token);
                if (!"ADMIN".equals(role)) {
                    log.warn("Доступ запрещён для пользователя {}: нет прав ADMIN", userId);
                    sendError(response, 403, "Доступ запрещён. Требуются права администратора");
                    return;
                }
            }

            request.setAttribute("userId", userId);
            request.setAttribute("role", jwtTokenProvider.getRoleFromToken(token));

            filterChain.doFilter(request, response);

        }
        catch (Exception e) {
            log.error("Ошибка аутентификации для запроса {}: {}", path, e.getMessage());
            sendError(response, 401, "Ошибка авторизации: " + e.getMessage());
        }
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    private void sendError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        MessageResponse errorResponse = new MessageResponse(message);
        String json = objectMapper.writeValueAsString(errorResponse);

        response.getWriter().write(json);
        response.getWriter().flush();
    }
}