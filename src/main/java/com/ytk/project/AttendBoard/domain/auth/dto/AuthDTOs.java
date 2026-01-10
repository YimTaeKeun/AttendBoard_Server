package com.ytk.project.AttendBoard.domain.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.ytk.project.AttendBoard.domain.usr.entity.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;

public class AuthDTOs {
    /**
     *
     * */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record SocialLoginRequest(
            @Schema(description = "사용자가 가입/로그인 예정인 서비스 이름을 의미합니다")
            String service,
            @Schema(description = "로그인/회원가입에 사용하는 토큰/코드 등의 정보를 의미합니다.")
            String token,
            @Schema(description = "redirectUri가 필요한 곳에서만 사용합니다.")
            String redirectUri
    ) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record AuthResponse(TokenResponse token, UserResponse userInfo) {}

    public record LogoutRequestDto(
            @Schema(description = "로그아웃을 위해 현재 가지고 있는 리프레시 토큰이 필요합니다.")
            String refreshToken
    ){}

    public record RefreshRequestDto(
            @Schema(description = "리프레시 토큰")
            String refreshToken
    ){}

    public record TokenResponse(String accessToken, String refreshToken) {}

    /**
     * 소셜 로그인 진행 후 LoginRegisterService에 넘겨주는 DTO를 말합니다.
     * */
    public record UserServiceResponse(
            String userName,
            String socialUniqueId
    ) {}

    /**
     * 사용자에게 표시할 떄 사용하는 DTO입니다.
     * */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record UserResponse(
            @Schema(description = "사용자의 아이디 입니다.")
            Long userId,
            @Schema(description = "사용자의 이름을 의미합니다.")
            String userName,
            @Schema(description = "사용자의 역할을 의미합니다.")
            UserRole role
    ){}
}
