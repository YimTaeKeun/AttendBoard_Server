package com.ytk.project.AttendBoard.domain.auth.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.ytk.project.AttendBoard.domain.auth.dto.AuthDTOs;
import com.ytk.project.AttendBoard.global.exception.BadRequestException;
import com.ytk.project.AttendBoard.global.externalApi.KakaoApiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KakaoWebLoginRegister implements SocialLoginRegister{
    // 카카오 api 클라이언트 가져옵니다.
    private final KakaoApiClient kakaoApiClient;

    /**
     * 인가 코드와 redirectUri를 조합하여 카카오 액세스 토큰을 가져온 뒤,
     * */
    @Override
    public AuthDTOs.UserServiceResponse fetchUserInfo(AuthDTOs.SocialLoginRequest request) {
        // 인가 코드 정보와 redirectUri를 조합하여 로그인
        String authCode = request.token(); // authCode를 가져옵니다.
        String redirectUri = request.redirectUri(); // 리다이렉트 uri 가져옴
        if(authCode == null || redirectUri == null) throw new BadRequestException("로그인에 필요한 필수 파라미터 부재.");
        JsonNode kakaoTokenResponse = kakaoApiClient.getToken(authCode, redirectUri);
        String accessToken = kakaoTokenResponse.get("access_token").asText();
        JsonNode kakaoUserInfoResponse = kakaoApiClient.fetchUserInfo(accessToken);
        JsonNode kakaoAccount = kakaoUserInfoResponse.get("kakao_account");
        JsonNode profile = kakaoAccount.get("profile");
        String nickname = profile.get("nickname").asText();
        String id = kakaoUserInfoResponse.get("id").asText();
        return new AuthDTOs.UserServiceResponse(
                nickname,
                id
        );
    }
}
