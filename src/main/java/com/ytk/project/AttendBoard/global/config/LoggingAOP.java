package com.ytk.project.AttendBoard.global.config;

import com.ytk.project.AttendBoard.global.log.LogHandler;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.event.Level;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

/**
 * 디버깅용으로 사용되는 로깅 AOP 입니다.
 * */
@Configuration
@Aspect
@Slf4j
public class LoggingAOP {
    private Level serviceLoggingLevel = Level.DEBUG;
    private Level allLoggingLevel = Level.TRACE;

    private Level exceptionLoggingLevel = Level.DEBUG;

    @Before("servicePointcut()")
    public void printServiceLog(JoinPoint joinPoint) {
        LogHandler.printLog(serviceLoggingLevel, "Executed Service Class: " + joinPoint.getSignature().getDeclaringTypeName());
        LogHandler.printLog(serviceLoggingLevel, "Executed Service Method: " + joinPoint.getSignature().getName() + ", Args: " + Arrays.toString(joinPoint.getArgs()));
    }

    @Around("(servicePointcut() || trackTimePointcut()) && !skipAOPLog()")
    public Object printServiceExecutedTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        // 실행 시작
        Object proceed = joinPoint.proceed();
        // 실행 종료
        long endTime = System.currentTimeMillis();
        long executeTime = endTime - startTime;
        LogHandler.printLog(
                serviceLoggingLevel,
                "Executed (" + joinPoint.getSignature().getDeclaringTypeName() + ") in " + executeTime + " ms"
        );
        return proceed;
    }

    @Before("allPointcut()")
    public void printAllLog(JoinPoint joinPoint) {
        LogHandler.printLog(allLoggingLevel, "Executed: " + joinPoint);
    }

    @AfterThrowing(
            pointcut = "allPointcut()",
            throwing = "exception"
    )
    public void printAllThrowing(JoinPoint joinPoint, Exception exception) {
        LogHandler.printLog(
                exceptionLoggingLevel,
                "EXCEPTION METHOD: " + joinPoint.toString() + " EX: " + exception.toString()
        );
    }

    @Pointcut("execution(* com.ytk.project.AttendBoard.domain.*.service.*.*(..))")
    private void servicePointcut(){}

    @Pointcut("execution(* com.ytk.project.AttendBoard.*.*.*.*.*(..))")
    private void allPointcut(){}

    @Pointcut("@annotation(com.ytk.project.AttendBoard.global.log.TrackTime)")
    private void trackTimePointcut(){}

    @Pointcut("@annotation(com.ytk.project.AttendBoard.global.log.SkipAOPLog)")
    private void skipAOPLog(){}
}
