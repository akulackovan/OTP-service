package org.otp.exception;

public class DeliveryOtpCodeException {

    public static class WrongTypeDelivery extends RuntimeException {
        public WrongTypeDelivery() {
            super("Выбранный способ отправки недоступен");
        }
    }

    public static class NullTypeFieldForDelivery extends RuntimeException {
        public NullTypeFieldForDelivery() {
            super("Не заполнена инфомация об отправки на выбранный сервис");
        }
    }

    public static class ErrorSendOtpCode extends RuntimeException {
        public ErrorSendOtpCode(String message) {
            super(message);
        }
    }

}
