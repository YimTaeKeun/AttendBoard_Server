package com.ytk.project.AttendBoard.domain.auth.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.ytk.project.AttendBoard.domain.auth.dto.AuthDTOs;
import com.ytk.project.AttendBoard.global.externalApi.KakaoApiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KakaoAppLoginRegister implements SocialLoginRegister{
    // 카카오 api 클라이언트 가져옵니다.
    private final KakaoApiClient kakaoApiClient;

    @Override
    public AuthDTOs.UserServiceResponse fetchUserInfo(AuthDTOs.SocialLoginRequest request) {
        // 카카오 서버를 통하여 유저 정보를 가져옵니다.
        JsonNode response = kakaoApiClient.fetchUserInfo(request.token());
        log.debug(response.asText());
        JsonNode kakaoAccount = response.get("kakao_account");
        JsonNode profile = kakaoAccount.get("profile");
        String nickname = profile.get("nickname").asText();
        String id = response.get("id").asText();
        return new AuthDTOs.UserServiceResponse(nickname, id);
    }
}
