package com.ytk.project.AttendBoard.global.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("BadRequestException 테스트")
class BadRequestExceptionTest {

    @Test
    @DisplayName("BadRequestException 생성 시 메시지가 정상적으로 설정된다")
    void createBadRequestException_WithMessage() {
        // given
        String errorMessage = "잘못된 요청입니다.";

        // when
        BadRequestException exception = new BadRequestException(errorMessage);

        // then
        assertThat(exception.getMessage()).isEqualTo(errorMessage);
    }

    @Test
    @DisplayName("BadRequestException의 예외 코드는 BAD_REQUEST이다")
    void badRequestException_HasCorrectExceptionCode() {
        // given
        BadRequestException exception = new BadRequestException("테스트 메시지");

        // when
        String exceptionCode = exception.getExceptionCode();

        // then
        assertThat(exceptionCode).isEqualTo("BAD_REQUEST");
    }

    @Test
    @DisplayName("BadRequestException의 HTTP 상태는 BAD_REQUEST(400)이다")
    void badRequestException_HasCorrectHttpStatus() {
        // given
        BadRequestException exception = new BadRequestException("테스트 메시지");

        // when
        HttpStatus httpStatus = exception.getHttpStatus();

        // then
        assertThat(httpStatus).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(httpStatus.value()).isEqualTo(400);
    }

    @Test
    @DisplayName("BadRequestException은 UnexpectedCustomException을 상속받는다")
    void badRequestException_ExtendsUnexpectedCustomException() {
        // given
        BadRequestException exception = new BadRequestException("테스트 메시지");

        // when & then
        assertThat(exception).isInstanceOf(UnexpectedCustomException.class);
        assertThat(exception).isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("빈 메시지로 BadRequestException을 생성할 수 있다")
    void createBadRequestException_WithEmptyMessage() {
        // given
        String emptyMessage = "";

        // when
        BadRequestException exception = new BadRequestException(emptyMessage);

        // then
        assertThat(exception.getMessage()).isEmpty();
        assertThat(exception.getExceptionCode()).isEqualTo("BAD_REQUEST");
    }

    @Test
    @DisplayName("긴 메시지로 BadRequestException을 생성할 수 있다")
    void createBadRequestException_WithLongMessage() {
        // given
        String longMessage = "이것은 매우 긴 에러 메시지입니다. ".repeat(10);

        // when
        BadRequestException exception = new BadRequestException(longMessage);

        // then
        assertThat(exception.getMessage()).isEqualTo(longMessage);
        assertThat(exception.getExceptionCode()).isEqualTo("BAD_REQUEST");
    }

    @Test
    @DisplayName("특수문자가 포함된 메시지로 BadRequestException을 생성할 수 있다")
    void createBadRequestException_WithSpecialCharacters() {
        // given
        String specialMessage = "잘못된 요청: 필수 파라미터 'userId'가 누락되었습니다! @#$%";

        // when
        BadRequestException exception = new BadRequestException(specialMessage);

        // then
        assertThat(exception.getMessage()).isEqualTo(specialMessage);
    }
}
