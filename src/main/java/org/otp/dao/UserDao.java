package org.otp.dao;

import org.otp.dto.request.RegistrationRequest;
import org.otp.model.User;

import java.util.List;

public interface UserDao {
    Long save(RegistrationRequest request, String hashedPassword);

    List<User> findAll();

    int deleteById(Long id);

    User findUserByLogin(String login);

    User findUserById(Long id);

    boolean existsAdmin();

    void updateTelegramChatId(Long id, String chatId);
}
