package com.ytk.project.AttendBoard.global.exception.controller;

import com.ytk.project.AttendBoard.global.exception.BadRequestException;
import com.ytk.project.AttendBoard.global.exception.UnexpectedCustomException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.event.Level;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomExceptionController 테스트")
class CustomExceptionControllerTest {

    @Mock
    private Environment environment;

    @InjectMocks
    private CustomExceptionController customExceptionController;

    @BeforeEach
    void setUp() {
        // 기본적으로 dev 프로필이 없는 상태로 설정
        when(environment.getActiveProfiles()).thenReturn(new String[]{});
    }

    @Test
    @DisplayName("BadRequestException 발생 시 적절한 응답이 반환된다 - dev 프로필 없음")
    void handleBadRequestException_WithoutDevProfile() {
        // given
        String errorMessage = "잘못된 요청입니다.";
        BadRequestException exception = new BadRequestException(errorMessage);

        // when
        ResponseEntity<ExceptionDTO> response = customExceptionController.handleCustomException(exception);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getExceptionCode()).isEqualTo("BAD_REQUEST");
        assertThat(response.getBody().getMessage()).isEqualTo(errorMessage);
        assertThat(response.getBody().getStackTrace()).isNull(); // dev 프로필이 없으면 null
    }

    @Test
    @DisplayName("BadRequestException 발생 시 StackTrace가 포함된다 - dev 프로필 활성화")
    void handleBadRequestException_WithDevProfile() {
        // given
        when(environment.getActiveProfiles()).thenReturn(new String[]{"dev"});
        String errorMessage = "잘못된 요청입니다.";
        BadRequestException exception = new BadRequestException(errorMessage);

        // when
        ResponseEntity<ExceptionDTO> response = customExceptionController.handleCustomException(exception);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getExceptionCode()).isEqualTo("BAD_REQUEST");
        assertThat(response.getBody().getMessage()).isEqualTo(errorMessage);
        assertThat(response.getBody().getStackTrace()).isNotNull(); // dev 프로필이 있으면 StackTrace 포함
        assertThat(response.getBody().getStackTrace()).isNotEmpty();
    }

    @Test
    @DisplayName("커스텀 예외 발생 시 적절한 HTTP 상태 코드와 예외 코드가 반환된다")
    void handleCustomException_ReturnsCorrectStatusAndCode() {
        // given
        TestCustomException exception = new TestCustomException("테스트 예외 발생");

        // when
        ResponseEntity<ExceptionDTO> response = customExceptionController.handleCustomException(exception);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getExceptionCode()).isEqualTo("TEST_EXCEPTION");
        assertThat(response.getBody().getMessage()).isEqualTo("테스트 예외 발생");
    }

    @Test
    @DisplayName("일반 Exception 발생 시 INTERNAL_SERVER_ERROR로 처리된다")
    void handleGeneralException_ReturnsInternalServerError() {
        // given
        Exception exception = new RuntimeException("예상치 못한 오류");

        // when
        ResponseEntity<ExceptionDTO> response = customExceptionController.handleException(exception);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getExceptionCode()).isEqualTo("INTERNAL SERVER ERROR");
        assertThat(response.getBody().getMessage()).isEqualTo("예상치 못한 오류");
        assertThat(response.getBody().getStackTrace()).isNull(); // dev 프로필이 없으면 null
    }

    @Test
    @DisplayName("일반 Exception 발생 시 StackTrace가 포함된다 - dev 프로필 활성화")
    void handleGeneralException_WithDevProfile_IncludesStackTrace() {
        // given
        when(environment.getActiveProfiles()).thenReturn(new String[]{"dev"});
        Exception exception = new RuntimeException("예상치 못한 오류");

        // when
        ResponseEntity<ExceptionDTO> response = customExceptionController.handleException(exception);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getExceptionCode()).isEqualTo("INTERNAL SERVER ERROR");
        assertThat(response.getBody().getMessage()).isEqualTo("예상치 못한 오류");
        assertThat(response.getBody().getStackTrace()).isNotNull();
        assertThat(response.getBody().getStackTrace()).isNotEmpty();
    }

    @Test
    @DisplayName("여러 프로필 중 dev가 있으면 StackTrace가 포함된다")
    void handleException_WithMultipleProfiles_IncludingDev() {
        // given
        when(environment.getActiveProfiles()).thenReturn(new String[]{"local", "dev", "test"});
        BadRequestException exception = new BadRequestException("테스트 메시지");

        // when
        ResponseEntity<ExceptionDTO> response = customExceptionController.handleCustomException(exception);

        // then
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStackTrace()).isNotNull();
    }

    // 테스트용 커스텀 예외 클래스
    private static class TestCustomException extends UnexpectedCustomException {
        public TestCustomException(String message) {
            super(Level.WARN, message);
        }

        @Override
        public String getExceptionCode() {
            return "TEST_EXCEPTION";
        }

        @Override
        public HttpStatus getHttpStatus() {
            return HttpStatus.NOT_FOUND;
        }
    }
}
