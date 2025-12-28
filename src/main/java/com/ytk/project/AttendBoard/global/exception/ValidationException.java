package com.ytk.project.AttendBoard.global.exception;

import org.slf4j.event.Level;
import org.springframework.http.HttpStatus;

public class ValidationException extends UnexpectedCustomException {
    private final String exceptionCode = "VALIDATION_EXCEPTION";
    private final HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

    public ValidationException(String message) {
        super(Level.INFO, message);
    }

    @Override
    public String getExceptionCode() {
        return exceptionCode;
    }

    @Override
    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}
