package org.otp.exception;

import org.otp.dto.response.MessageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({
            UserException.UserNotFoundException.class,
            UserException.RegisterParamsRequestIsNull.class,
            UserException.AdminIsExist.class,
            UserException.InvalidRole.class,
            UserException.InvalidRegisterParamsRequest.class
    })
    public ResponseEntity<?> handleUserUnauthorized(RuntimeException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new MessageResponse(e.getMessage()));
    }

    @ExceptionHandler({
            UserException.InvalidPasswordException.class,
            UserException.ErrorWithDeleteUser.class,
            UserException.UserWithLoginIsExist.class
    })
    public ResponseEntity<?> handleUserBadRequest(RuntimeException e) {
        return ResponseEntity.badRequest()
                .body(new MessageResponse(e.getMessage()));
    }

    @ExceptionHandler(OtpConfigException.InvalidCodeLength.class)
    public ResponseEntity<?> handleInvalidCodeLength(RuntimeException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new MessageResponse(e.getMessage()));
    }

    @ExceptionHandler({
            OtpConfigException.InvalidTtlSeconds.class,
            OtpConfigException.ParamsRequestIsNull.class
    })
    public ResponseEntity<?> handleOtpConfigBadRequest(RuntimeException e) {
        return ResponseEntity.badRequest()
                .body(new MessageResponse(e.getMessage()));
    }

    @ExceptionHandler({
            DeliveryOtpCodeException.WrongTypeDelivery.class,
            DeliveryOtpCodeException.NullTypeFieldForDelivery.class,
            DeliveryOtpCodeException.ErrorSendOtpCode.class
    })
    public ResponseEntity<?> handleDeliveryExceptions(RuntimeException e) {
        return ResponseEntity.badRequest()
                .body(new MessageResponse(e.getMessage()));
    }

    @ExceptionHandler({
            OtpCodeException.InvalidOtpCode.class,
            OtpCodeException.EmptyOtpCode.class,
            OtpCodeException.NullOperationOtpCode.class
    })
    public ResponseEntity<?> handleOtpCodeExceptions(RuntimeException e) {
        return ResponseEntity.badRequest()
                .body(new MessageResponse(e.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGenericException(Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new MessageResponse("Произошла ошибка на сервере"));
    }
}