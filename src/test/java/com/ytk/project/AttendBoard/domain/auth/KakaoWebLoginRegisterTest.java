package com.ytk.project.AttendBoard.domain.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ytk.project.AttendBoard.domain.auth.dto.AuthDTOs;
import com.ytk.project.AttendBoard.domain.auth.service.KakaoWebLoginRegister;
import com.ytk.project.AttendBoard.global.externalApi.KakaoApiClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
@DisplayName("카카오 웹 로그인/회원가입 테스트")
public class KakaoWebLoginRegisterTest {

    @Mock
    private KakaoApiClient kakaoApiClient;

    @InjectMocks
    private KakaoWebLoginRegister kakaoWebLoginRegister;

    @Test
    @DisplayName("api 문서에 맞게 적절히 사용자 정보가 추출된다.")
    void 유저정보_접근_테스트(){
        // give
        AuthDTOs.SocialLoginRequest mockRequest =
                new AuthDTOs.SocialLoginRequest("kakaoWeb", "test token", "test redirect");
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, String> tokenMap = Map.of(
                "access_token", "test token",
                "refresh_token", "test refresh"
        );
        JsonNode jsonNode = objectMapper.valueToTree(tokenMap);
        when(kakaoApiClient.getToken(any(), any())).thenReturn(jsonNode);

        Map<String, Object> userInfo = Map.of(
                "id", 123456789L,
                "kakao_account", Map.of(
                        "profile", Map.of(
                                "nickname", "hello"
                        )
                )
        );
        JsonNode response = objectMapper.valueToTree(userInfo);
        when(kakaoApiClient.fetchUserInfo(any())).thenReturn(response);

        // when
        AuthDTOs.UserServiceResponse serviceResponse = kakaoWebLoginRegister.fetchUserInfo(mockRequest);

        //then
        assertThat(serviceResponse).isNotNull();
        assertThat(serviceResponse.socialUniqueId()).isEqualTo("123456789");
        assertThat(serviceResponse.userName()).isEqualTo("hello");


    }

}
