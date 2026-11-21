package com.ytk.project.AttendBoard.global.exception.controller;

import com.ytk.project.AttendBoard.global.exception.UnexpectedCustomException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.ArrayList;
import java.util.List;

/**
 * 컨트롤러 내부에 요청이 진입한 순간부터 발생하는 모든 오류는 해당 클래스에서 처리합니다.
 * 다만, 컨트롤러 내부가 아닌, 그 전 단계, 예를들어 스프링 시큐리티 필터 체인에서는 해당 핸들러가 작동하지 않습니다.
 * */
@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class CustomExceptionController {
    private final Environment environment;


    /**
     * 예상되는 혹은 예상되었던 예외가 발생했을 때 아래 컨트롤러로 처리됩니다.
     * */
    @ExceptionHandler(UnexpectedCustomException.class)
    public ResponseEntity<ExceptionDTO> handleCustomException(UnexpectedCustomException exception) {
        ExceptionDTO dto = buildDto(
                exception.getExceptionCode(),
                exception
        );
        return ResponseEntity.status(exception.getHttpStatus()).body(dto);
    }


    /**
     * 처리하지 못한 예상치 못한 예외가 발생했을 때 아래 컨트롤러로 처리됩니다.
     * */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionDTO> handleException(Exception exception) {
        ExceptionDTO dto = buildDto(
                "INTERNAL SERVER ERROR",
                exception
        );
        log.error(exception.getMessage(), exception);
        return ResponseEntity.internalServerError().body(dto);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ExceptionDTO> handleNoResourceFoundException(NoResourceFoundException exception) {
        log.warn("유효하지 않은 리소스 요청 및 차단: {}", exception.getMessage());
        return ResponseEntity.notFound().build();
    }

    /**
     * 예외 메시지를 생성합니다. 만일 프로필이 dev 상태라면 예외 발생시 StackTrace를 모두 출력합니다.
     * */
    private ExceptionDTO buildDto(String exceptionCode, Exception ex) {
        boolean hasDev = hasProfile("dev");
        return ExceptionDTO.builder()
                .exceptionCode(exceptionCode)
                .message(ex.getMessage())
                .stackTrace((hasDev) ? stackTraceToList(ex.getStackTrace()) : null)
                .build();
    }

    private List<ExceptionDTO.StackTrace> stackTraceToList(StackTraceElement[] stackTraceElements){
        List<ExceptionDTO.StackTrace> list = new ArrayList<>();
        for(int i = 0; i < stackTraceElements.length; i++){
            list.add(new ExceptionDTO.StackTrace(stackTraceElements[i].toString()));
        }
        return list;
    }

    private boolean hasProfile(String profileName){
        String[] profiles = environment.getActiveProfiles();
        for(String profile : profiles){
            if(profile.equalsIgnoreCase(profileName)) return true;
        }
        return false;
    }

}
