package org.otp.service;

import lombok.extern.slf4j.Slf4j;
import org.mindrot.jbcrypt.BCrypt;
import org.otp.dao.UserDao;
import org.otp.dto.request.AuthRequest;
import org.otp.dto.request.RegistrationRequest;
import org.otp.dto.response.InfoUserResponse;
import org.otp.exception.UserException;
import org.otp.model.User;
import org.otp.validator.UserRegistrationValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class AuthService {
    @Autowired
    private UserDao userDao;

    @Autowired
    private UserRegistrationValidator validator;


    public User login(AuthRequest request) {
        User user = userDao.findUserByLogin(request.getLogin());
        if (user == null) {
            log.warn("Пользователь не найден: login: {}", request.getLogin());
            throw new UserException.UserNotFoundException(request.getLogin());
        }
        if (!BCrypt.checkpw(request.getPassword(), user.getPasswordHash())) {
            log.warn("Пароль пользователя не совпал: login: {}, password: {}", request.getLogin(), request.getPassword());
            throw new UserException.InvalidPasswordException();
        }
        return user;
    }

    @Transactional
    public InfoUserResponse registration(RegistrationRequest request){
        if ("ADMIN".equals(request.getRole()) && userDao.existsAdmin()) {
            log.warn("Выполнена попытка регистрации второго администратора");
            throw new UserException.AdminIsExist();
        }
        if (userDao.findUserByLogin(request.getLogin()) != null) {
            log.warn("Пользователь с логином существует: login: {}", request.getLogin());
            throw new UserException.UserWithLoginIsExist(request.getLogin());
        }
        if (request.getRole() == null || request.getRole().trim().isEmpty()) {
            log.debug("Пользователю установлена роль USER: login={}", request.getLogin());
            request.setRole("USER");
        }
        validator.validate(request);

        String hashedPassword = BCrypt.hashpw(request.getPassword(), BCrypt.gensalt());
        Long userId = userDao.save(request, hashedPassword);

        if (userId != null) {
            return new InfoUserResponse("Пользователь успешно зарегистрирован", userId);
        } else {
            return new InfoUserResponse( "Ошибка при регистрации пользователя", null);
        }
    }
}
