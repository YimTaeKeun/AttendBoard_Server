package com.ytk.project.AttendBoard.domain.auth.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.ytk.project.AttendBoard.domain.auth.dto.AuthDTOs;
import com.ytk.project.AttendBoard.global.exception.BadRequestException;
import com.ytk.project.AttendBoard.global.externalApi.NaverApiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NaverAppLoginRegister implements SocialLoginRegister{
    private final NaverApiClient apiClient;
    @Override
    public AuthDTOs.UserServiceResponse fetchUserInfo(AuthDTOs.SocialLoginRequest request) {
        JsonNode jsonNode = apiClient.fetchUserInfo(request.token());
        JsonNode response = jsonNode.get("response");
        if(response == null) throw new BadRequestException("토큰 정보 잘못됨");
        JsonNode name = response.get("name");
        JsonNode sId = response.get("id");
        if(name == null || sId == null) throw new BadRequestException("토큰 정보 잘못됨");
        return new AuthDTOs.UserServiceResponse(name.asText(), sId.asText());
    }
}
