package com.ytk.project.AttendBoard.domain.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.ytk.project.AttendBoard.domain.usr.entity.UserRole;

public class AuthDTOs {
    /**
     *
     * */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record SocialLoginRequest(
            String service,
            String token,
            String redirectUri
    ) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record AuthResponse(TokenResponse token) {}

    private record TokenResponse(String accessToken, String refreshToken) {}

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
    private record UserResponse(
            Long userId,
            String userName,
            UserRole role
    ){}
}
