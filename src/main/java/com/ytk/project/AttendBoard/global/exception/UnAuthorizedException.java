package com.ytk.project.AttendBoard.global.exception;

import org.slf4j.event.Level;
import org.springframework.http.HttpStatus;

public class UnAuthorizedException extends UnexpectedCustomException {
    private final String exceptionCode = "UNAUTHORIZED";
    private final HttpStatus httpStatus = HttpStatus.UNAUTHORIZED;
    public UnAuthorizedException(String message) {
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
