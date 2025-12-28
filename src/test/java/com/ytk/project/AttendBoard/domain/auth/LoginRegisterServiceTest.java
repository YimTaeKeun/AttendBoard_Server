package com.ytk.project.AttendBoard.domain.auth;

import com.ytk.project.AttendBoard.domain.auth.service.KakaoWebLoginRegister;
import com.ytk.project.AttendBoard.domain.auth.service.LoginRegisterService;
import com.ytk.project.AttendBoard.domain.auth.service.SocialLoginRegister;
import com.ytk.project.AttendBoard.domain.usr.dto.UserMapper;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import com.ytk.project.AttendBoard.domain.usr.entity.UserRole;
import com.ytk.project.AttendBoard.domain.usr.repository.UserRepository;
import com.ytk.project.AttendBoard.domain.usr.service.UserService;
import com.ytk.project.AttendBoard.global.externalApi.KakaoApiClient;
import com.ytk.project.AttendBoard.global.jwt.token.TokenManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("로그인/회원가입 로직 테스트")
public class LoginRegisterServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private UserService userService;
    @Mock
    private TokenManager tokenManager;
    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private LoginRegisterService loginRegisterService;

    @BeforeEach
    void setUp() {
        Optional<User> mockUser = Optional.of(new User(
                UserRole.TEACHER,
                "YTK",
                "YTK_ID",
                "kakaoWeb"

        ));
        when(tokenManager.issueAccessToken(any()))
                .thenReturn("access_token");
        when(tokenManager.issueRefreshToken(any()))
                .thenReturn("refresh_token");
        when(userRepository.findBySocialUniqueIdAndRegisterService(any(), any()))
                .thenReturn(mockUser);
    }


}
