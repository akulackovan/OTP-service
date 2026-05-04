package org.otp.dao.impl;

import lombok.extern.slf4j.Slf4j;
import org.otp.dao.UserDao;
import org.otp.dto.request.RegistrationRequest;
import org.otp.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;

@Slf4j
@Repository
public class UserDaoImpl implements UserDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public Long save(RegistrationRequest request, String hashedPassword) {
        log.debug("Сохранение пользователя: login={}, role={}", request.getLogin(), request.getRole());
        String sql = "INSERT INTO users (login, passwordHash, user_role, email, phone, telegram) " +
                "VALUES (?, ?, CAST(? AS user_role), ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, request.getLogin());
            ps.setString(2, hashedPassword);
            ps.setString(3, request.getRole());
            ps.setString(4, request.getEmail());
            ps.setString(5, request.getPhone());
            ps.setString(6, request.getTelegram());
            return ps;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        log.debug("Пользователь сохранён: login={}, id={}", request.getLogin(), generatedId);
        return generatedId != null ? generatedId.longValue() : null;
    }

    @Override
    public boolean existsAdmin() {
        log.debug("Проверка существования администратора");
        String sql = "SELECT COUNT(*) FROM users WHERE user_role = 'ADMIN'::user_role";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        boolean exists = count != null && count > 0;
        log.debug("Администратор существует: {}", exists);
        return exists;
    }

    @Override
    public User findUserByLogin(String login) {
        log.debug("Поиск пользователя по логину: {}", login);
        String sql = "SELECT id, login, passwordHash, user_role::text as user_role, email, phone, telegram, telegram_chatid as telegramChatId FROM users WHERE login = ?";
        try {
            User user = jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(User.class), login);
            log.debug("Пользователь найден: id={}, login={}", user.getId(), user.getLogin());
            return user;
        }
        catch (EmptyResultDataAccessException e) {
            log.debug("Пользователь с логином {} не найден", login);
            return null;
        }
    }

    @Override
    public User findUserById(Long id) {
        log.debug("Поиск пользователя по ID: {}", id);
        String sql = "SELECT id, login, passwordHash, user_role::text as user_role, email, phone, telegram, telegram_chatid as telegramChatId FROM users WHERE id = ?";
        try {
            User user = jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(User.class), id);
            log.debug("Пользователь найден: id={}, login={}", user.getId(), user.getLogin());
            return user;
        }
        catch (EmptyResultDataAccessException e) {
            log.warn("Пользователь с ID {} не найден", id);
            return null;
        }
    }

    @Override
    public List<User> findAll() {
        log.debug("Получение всех пользователей (исключая администраторов)");
        String sql = "SELECT id, login, passwordHash, user_role::text as user_role, email, phone, telegram, telegram_chatid as telegramChatId FROM users WHERE user_role != 'ADMIN'::user_role";
        List<User> users = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(User.class));
        log.debug("Найдено пользователей (не администраторов): {}", users.size());
        return users;
    }

    @Override
    public int deleteById(Long id) {
        log.debug("Удаление пользователя с ID: {}", id);
        String sql = "DELETE FROM users WHERE id = ?";
        int rowsAffected = jdbcTemplate.update(sql, id);
        if (rowsAffected > 0) {
            log.info("Пользователь с ID {} удалён", id);
        } else {
            log.warn("Пользователь с ID {} не найден для удаления", id);
        }
        return rowsAffected;
    }

    @Override
    public void updateTelegramChatId(Long id, String chatId) {
        log.debug("Обновление чата пользователя: id={}, chatId={}", id, chatId);
        jdbcTemplate.update("UPDATE users SET telegram_chatid = ? WHERE id = ?", chatId, id);
        log.debug("Добавлен id чата: id={}, chatId={}", id, chatId);
    }

}