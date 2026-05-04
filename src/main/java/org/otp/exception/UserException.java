package org.otp.exception;

public class UserException {
    public static class InvalidRole extends RuntimeException {
        public InvalidRole() {
            super("Роль может быть только USER или ADMIN.");
        }
    }

    public static class UserNotFoundException extends RuntimeException {
        public UserNotFoundException(String login) {
            super("Пользователь с логином " + login + " не найден.");
        }
    }

    public static class AdminIsExist extends RuntimeException {
        public AdminIsExist() {
            super("Администратор уже существует.");
        }
    }

    public static class UserWithLoginIsExist extends RuntimeException {
        public UserWithLoginIsExist(String login) {
            super("Пользователь с логином " + login + " уже существует.");
        }
    }

    public static class InvalidPasswordException extends RuntimeException {
        public InvalidPasswordException() {
            super("Введен неверный пароль");
        }
    }

    public static class ErrorWithDeleteUser extends RuntimeException {
        public ErrorWithDeleteUser() {
            super("Ошибка при удалении пользователя");
        }
    }

    public static class RegisterParamsRequestIsNull extends RuntimeException {
        public RegisterParamsRequestIsNull(String field) {
            super("Поле " + field + " не должно быть пустым");
        }
    }

    public static class InvalidRegisterParamsRequest extends RuntimeException {
        public InvalidRegisterParamsRequest(String message) {
            super(message);
        }
    }


}
