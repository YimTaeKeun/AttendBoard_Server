package com.ytk.project.AttendBoard.global.exception;

import org.slf4j.event.Level;
import org.springframework.http.HttpStatus;

public class ObjectNotFoundException extends UnexpectedCustomException {
    private final String exceptionCode = "NOT_FOUND";
    private final HttpStatus httpStatus = HttpStatus.NOT_FOUND;
    public ObjectNotFoundException(String message) {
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
