package com.ytk.project.AttendBoard.domain.auth.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.ytk.project.AttendBoard.domain.auth.dto.AuthDTOs;
import com.ytk.project.AttendBoard.global.externalApi.KakaoApiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KakaoAppLoginRegister implements SocialLoginRegister{
    // 카카오 api 클라이언트 가져옵니다.
    private final KakaoApiClient kakaoApiClient;

    @Override
    public AuthDTOs.UserServiceResponse fetchUserInfo(AuthDTOs.SocialLoginRequest request) {
        // 액세스 토큰을 이용하여 사용자 정보를 가져옵니다.
        JsonNode response = kakaoApiClient.fetchUserInfo(request.token());
        return null;
    }
}
