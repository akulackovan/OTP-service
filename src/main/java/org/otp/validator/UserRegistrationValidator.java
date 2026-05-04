package org.otp.validator;

import lombok.extern.slf4j.Slf4j;
import org.otp.dto.request.RegistrationRequest;
import org.otp.exception.UserException;
import org.springframework.stereotype.Component;

@Slf4j
@Component

public class UserRegistrationValidator {

    public void validate(RegistrationRequest request) {
        validateLogin(request.getLogin());
        validatePassword(request.getPassword());
        validateEmail(request.getEmail());
        validatePhone(request.getPhone());
        validateTelegram(request.getTelegram());
        validateRole(request.getRole());
    }

    private void validateLogin(String login) {
        validateEmptyField(login, "Логин");
        validateContentField(login, "Логин");
        validateLengthField(login, "Логин", 3, 50);
    }

    private void validatePassword(String password) {
        validateEmptyField(password, "Пароль");
        validateContentField(password, "Пароль");
        validateLengthField(password, "Пароль", 6, 20);
    }

    private void validateEmail(String email) {
        validateEmptyField(email, "email");
        if (!email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
            log.warn("Пользователь ввел неподдерживаемые символы для email {}", email);
            throw new UserException.InvalidRegisterParamsRequest(
                    "email пользователя введен в неверном формате. Введите в формате your_email@example.com");
        }
        validateLengthField(email, "email", 3, 100);
    }

    private void validatePhone(String phone) {
        validateEmptyField(phone, "Телефон");
        if (!phone.matches("^8\\d{10}$")) {
            log.warn("Пользователь ввел неподдерживаемые символы для телефона {}", phone);
            throw new UserException.InvalidRegisterParamsRequest(
                    "Телефон пользователя введен в неверном формате. Введите в формате 89001234567");
        }
    }

    private void validateTelegram(String telegram) {
        validateEmptyField(telegram, "Телеграм");
        if (!telegram.matches("^[a-zA-Z][_a-zA-Z0-9]+[a-zA-Z0-9]$")) {
            log.warn("Пользователь ввел неподдерживаемые символы для Telegram {}", telegram);
            throw new UserException.InvalidRegisterParamsRequest(
                    "Telegram пользователя может содержать только буквы, цифры и нижнее подчеркивание. Начало должно начинаться с буквы.");
        }
        validateLengthField(telegram, "Телеграм", 3, 100);
    }

    private void validateRole(String role) {
        if (!role.equals("ADMIN") && !role.equals("USER")) {
            log.warn("Неверная роль: {}", role);
            throw new UserException.InvalidRole();
        }
    }


    private void validateEmptyField(String field, String nameFiled) {
        if (field == null || field.trim().isEmpty()) {
            log.warn("Пользователь не заполнил поле {}", nameFiled);
            throw new UserException.RegisterParamsRequestIsNull(nameFiled);
        }
    }

    private void validateContentField(String field, String nameFiled) {
        if (!field.matches("^[a-zA-Z0-9]+$")) {
            log.warn("Пользователь ввел неподдерживаемые символы для {} {}", nameFiled, field);
            throw new UserException.InvalidRegisterParamsRequest(
                    nameFiled + " пользователя может содержать только буквы и цифры");
        }
    }

    private void validateLengthField(String field, String nameFiled, int min, int max) {
        if (field.length() < min || field.length() > max) {
            log.warn("{} должен содержать от {} до {} символов: login={}", nameFiled, min, max, field);
            throw new UserException.InvalidRegisterParamsRequest(
                    nameFiled + " пользователя может содержать от " + min + " до " + max + " символов");
        }
    }


}
