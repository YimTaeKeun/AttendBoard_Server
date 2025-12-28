package com.ytk.project.AttendBoard.global.exception;

import org.slf4j.event.Level;
import org.springframework.http.HttpStatus;

public class ExternalServerException extends UnexpectedCustomException {
    private final String exceptionCode = "EXTERNAL_SERVER_ERROR";
    private final HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;

    public ExternalServerException(String message) {
        super(Level.WARN, message);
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
