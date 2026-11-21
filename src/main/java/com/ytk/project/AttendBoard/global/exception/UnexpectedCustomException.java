package com.ytk.project.AttendBoard.global.exception;

import com.ytk.project.AttendBoard.global.log.LogHandler;
import org.slf4j.event.Level;
import org.springframework.http.HttpStatus;

/**
 * 예상치 못한 예외가 발생했을 시에 발생하는 예외입니다.
 * 모든 커스텀 예외는 항상 해당 클래스를 상속받습니다.
 * */
public abstract class UnexpectedCustomException extends RuntimeException {
    public UnexpectedCustomException(Level level, String message) {
        super(message);
        LogHandler.printLog(level, message, this); // 로그 레벨에 맞게 출력합니다.
    }

    public abstract String getExceptionCode();
    public abstract HttpStatus getHttpStatus();
}
