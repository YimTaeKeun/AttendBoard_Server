package com.ytk.project.AttendBoard.global.log;


import com.ytk.project.AttendBoard.global.exception.UnexpectedCustomException;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.event.Level;
/**
 * 로그를 레벨에 따라 출력하도록 도와주는 클래스입니다.
 * */
@Slf4j
public class LogHandler {
    /**
     * 로그레벨에 따라서 로그를 출력합니다.
     * @param level 로그 레벨을 의미합니다.
     * @param message 로그 메시지를 의미합니다.
     * */
    public static void printLog(Level level, String message, UnexpectedCustomException exception) {
        printLog(level, message);
        // 정확한 스택 트레이스 로그 찍음
        log.debug("Stack Trace", exception);
    }

    public static void printLog(Level level, String message) {
        if (level == Level.ERROR) log.error(message);
        else if (level == Level.WARN) log.warn(message);
        else if (level == Level.INFO) log.info(message);
        else if (level == Level.DEBUG) log.debug(message);
        else if (level == Level.TRACE) log.trace(message);
    }
}
