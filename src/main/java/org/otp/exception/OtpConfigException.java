package org.otp.exception;

public class OtpConfigException {
    public static class InvalidCodeLength extends RuntimeException {
        public InvalidCodeLength() {
            super("Длина кода должна быть от 4 до 10 символов");
        }
    }

    public static class InvalidTtlSeconds extends RuntimeException {
        public InvalidTtlSeconds() {
            super("TTL должен быть от 30 до 600 секунд");
        }
    }

    public static class ParamsRequestIsNull extends RuntimeException {
        public ParamsRequestIsNull() {
            super("Не указаны параметры для обновления");
        }
    }
}
