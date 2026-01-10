package com.ytk.project.AttendBoard.domain.auth.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.ytk.project.AttendBoard.domain.auth.dto.AuthDTOs;
import com.ytk.project.AttendBoard.global.exception.BadRequestException;
import com.ytk.project.AttendBoard.global.externalApi.NaverApiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
public class NaverWebLoginRegister implements SocialLoginRegister{
    private final NaverApiClient naverApiClient;
    @Override
    public AuthDTOs.UserServiceResponse fetchUserInfo(AuthDTOs.SocialLoginRequest request) {
        String redirectUri = request.redirectUri();
        String code = request.token();
        if(code == null || redirectUri == null) throw new BadRequestException("로그인에 필요한 필수 파라미터 부재.");
        JsonNode tokenInfo = naverApiClient.getToken(code, redirectUri);
        String accessToken = tokenInfo.get("access_token").asText();
        JsonNode response = naverApiClient.fetchUserInfo(accessToken).get("response");
        String nickname = response.get("nickname").asText();
        String socialUniqueId = response.get("id").asText();
        return new AuthDTOs.UserServiceResponse(nickname, socialUniqueId);
    }
}
