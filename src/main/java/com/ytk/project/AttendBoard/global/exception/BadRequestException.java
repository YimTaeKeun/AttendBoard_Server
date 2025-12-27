package com.ytk.project.AttendBoard.global.exception;

import org.slf4j.event.Level;
import org.springframework.http.HttpStatus;

/**
 * 사용자가 요청을 잘못 보낸 경우에 발생합니다.
 * */
public class BadRequestException extends UnexpectedCustomException {
    private final String exceptionCode = "BAD_REQUEST";
    private final HttpStatus nowHttpStatus = HttpStatus.BAD_REQUEST;

    public BadRequestException(String message) {
        super(Level.INFO, message);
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
