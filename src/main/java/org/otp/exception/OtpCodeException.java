package org.otp.exception;

public class OtpCodeException {

    public static class InvalidOtpCode extends RuntimeException {
        public InvalidOtpCode() {
            super("Введен неверный код");
        }
    }

    public static class EmptyOtpCode extends RuntimeException {
        public EmptyOtpCode() {
            super("Код не может быть пустым");
        }
    }

    public static class NullOperationOtpCode extends RuntimeException {
        public NullOperationOtpCode() {
            super("Не заполнена операция для OTP-кода");
        }
    }
}
