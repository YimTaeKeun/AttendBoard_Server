package com.ytk.project.AttendBoard.global.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

/**
 * 디버깅용으로 사용되는 로깅 AOP 입니다.
 * */
@Configuration
@Aspect
@Slf4j
public class LoggingAOP {

    @Before("execution(* com.ytk.project.AttendBoard.domain.*.service.*.*(..))")
    public void printLog(JoinPoint joinPoint) {
        log.debug("Executed Class: " + joinPoint.getSignature().getDeclaringTypeName());
        log.debug("Executed Method: " + joinPoint.getSignature().getName() + ", Args: " + Arrays.toString(joinPoint.getArgs()));
    }
}
