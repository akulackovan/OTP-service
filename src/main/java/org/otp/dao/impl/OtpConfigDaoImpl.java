package org.otp.dao.impl;

import lombok.extern.slf4j.Slf4j;
import org.otp.dao.OtpConfigDao;
import org.otp.model.OtpConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Repository
public class OtpConfigDaoImpl implements OtpConfigDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void updateConfig(Integer codeLength, Integer ttlSeconds) {
        log.debug("Обновление конфигурации OTP: codeLength={}, ttlSeconds={}", codeLength, ttlSeconds);
        StringBuilder sql = new StringBuilder("UPDATE otp_config SET ");
        List<Object> params = new ArrayList<>();
        if (codeLength != null) {
            sql.append("code_length = ?");
            params.add(codeLength);
        }
        if (ttlSeconds != null) {
            if (codeLength != null) sql.append(", ");
            sql.append("ttl_seconds = ?");
            params.add(ttlSeconds);
        }
        sql.append(" WHERE id = 1");
        jdbcTemplate.update(sql.toString(), params.toArray());
        log.debug("Конфигурация OTP обновлена");
    }

    @Override
    public OtpConfig getConfig() {
        log.debug("Получение конфигурации OTP");
        String sql = "SELECT id, code_length as codeLength, ttl_seconds as ttlSeconds FROM otp_config WHERE id = 1";
        OtpConfig config = jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(OtpConfig.class));
        log.debug("Конфигурация OTP: codeLength={}, ttlSeconds={}",
                config.getCodeLength(), config.getTtlSeconds());
        return config;
    }
}
