package com.ytk.project.AttendBoard.global.exception;

import org.slf4j.event.Level;
import org.springframework.http.HttpStatus;

public class Forbidden extends UnexpectedCustomException {
    private final String exceptionCode = "FORBIDDEN";
    private final HttpStatus nowHttpStatus = HttpStatus.FORBIDDEN;

    public Forbidden(String message) {
        super(Level.WARN, message);
    }

    @Override
    public String getExceptionCode() {
        return exceptionCode;
    }

    @Override
    public HttpStatus getHttpStatus() {
        return nowHttpStatus;
    }
}
