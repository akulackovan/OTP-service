package org.otp.dao.impl;

import lombok.extern.slf4j.Slf4j;
import org.otp.dao.OtpCodeDao;
import org.otp.model.OtpCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.time.LocalDateTime;

@Slf4j
@Repository
public class OtpCodeDaoImpl implements OtpCodeDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void save(OtpCode otpCode) {
        log.debug("Сохранение кода для пользователя: userId: {}", otpCode.getUserId());
        String sql = "INSERT INTO otp_code (user_id, code, operation, status, created_at, expires_at) " +
                "VALUES (?, ?, ?, CAST(? AS otp_status), ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setLong(1, otpCode.getUserId());
            ps.setString(2, otpCode.getCode());
            ps.setString(3, otpCode.getOperation());
            ps.setString(4, otpCode.getStatus().name());
            ps.setTimestamp(5, java.sql.Timestamp.valueOf(otpCode.getCreatedAt()));
            ps.setTimestamp(6, java.sql.Timestamp.valueOf(otpCode.getExpiresAt()));
            return ps;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId != null) {
            otpCode.setId(generatedId.longValue());
        }
    }


    @Override
    public void updateExpiredStatus() {
        log.debug("Обновление статусов OTP-кодов на EXPIRED");

        String sql = "UPDATE otp_code SET status = CAST('EXPIRED' AS otp_status) " +
                "WHERE status = CAST('ACTIVE' AS otp_status) AND expires_at < ?";

        int rowsAffected = jdbcTemplate.update(sql, java.sql.Timestamp.valueOf(LocalDateTime.now()));
        log.debug("Данные статусов OTP-кодов обновлены на EXPIRED: count: {}", rowsAffected);
    }


    @Override
    public OtpCode getLastOtpCodeByUser(Long userId, String operation) {
        log.debug("Получить последний OTP-код для пользователя: userId={}", userId);
        // ищет только последний активный код, который был отправлен пользователю и сравниваем с code
        try {
            String sql = """
                      SELECT id, code, status, expires_at FROM otp_code
                      WHERE user_id = ? AND status = CAST('ACTIVE' AS otp_status) AND operation=?
                      ORDER BY created_at DESC
                      LIMIT 1
                    """;
            OtpCode otpCode = jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(OtpCode.class), userId,
                    operation);
            log.debug("Найден код: code={}", otpCode.getCode());
            return otpCode;
        }
        catch (EmptyResultDataAccessException e) {
            log.warn("Код для пользователя с ID {} не найден", userId);
            return null;
        }
    }

    @Override
    public void setExpiredOtpCode(Long id) {
        log.debug("Установить, что код просрочен: id={}", id);
        jdbcTemplate.update("UPDATE otp_code SET status = 'EXPIRED' WHERE id = ?", id);
    }

    @Override
    public void setUsedOtpCode(Long id) {
        log.debug("Установить, что код использован: id={}", id);
        String updateSql = "UPDATE otp_code SET status = 'USED', used_at = ? WHERE id = ?";
        jdbcTemplate.update(updateSql,
                java.sql.Timestamp.valueOf(LocalDateTime.now()),
                id
        );
    }

}
