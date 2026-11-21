package com.ytk.project.AttendBoard.global.externalApi;

import com.fasterxml.jackson.databind.JsonNode;
import com.ytk.project.AttendBoard.global.externalApi.handler.ExternalApiResponseHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * 카카오 API 서버와 통신을 하는 역할을 담당합니다.
 * */
@Component
public class KakaoApiClient {
    private final WebClient kakaoAuthWebClient;
    private final WebClient kakaoApiWebClient;
    private final ExternalApiResponseHandler externalApiResponseHandler;

    @Value("${KAKAO_REST_API_KEY}")
    private String KAKAO_REST_API_KEY;
    @Value("${KAKAO_CLIENT_SECRET}")
    private String KAKAO_CLIENT_SECRET;


    /**
     * 사용자 정보에 접근합니다.
     * 200 ok 응답 정보 (필수 정보 & 필요 정보만)
     * @param accessToken 액세스 토큰을 의미합니다.
     * @return JsonNode 형식
     * <h4>Return</h4>
     * id: 회원번호
     * <br/>
     * kakao_account: 카카오 계정 정보 (KakaoAccount)
     * <br/>
     * kakao_account.profile: 프로필 정보
     * <br/>
     * kakao_account.profile.nickname: 닉네임
     * <br/>
     * name: 카카오 계정 이름
     * */
    public JsonNode fetchUserInfo(String accessToken) {
        // 액세스 토큰을 이용하여 사용자 정보를 가져옵니다.
        String fetchUserUri = "/v2/user/me";
        WebClient.ResponseSpec RawResponse = kakaoApiWebClient.get()
                .uri(fetchUserUri) // uri를 설정합니다.
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .header(HttpHeaders.CONTENT_TYPE, "application/x-www-form-urlencoded")
                .retrieve(); // 응답을 가져옵니다.
        // 오류 핸들링을 포함한 처리를 한 뒤 최종적인 응답을 가져옵니다.
        return externalApiResponseHandler.handleResponse(RawResponse, JsonNode.class);
    }



    /**
     * 웹 카카오 로그인을 이용할 때 사용되는 메서드이며, 카카오 서버로부터 액세스 토큰과 리프레시 토큰을 가져옵니다.
     * @param code 인가 코드를 말합니다.
     * @param redirectUri 인가 코드를 발급 받았을 때 사용한 redirectUri를 의미합니다.
     * */
    public JsonNode getToken(String code, String redirectUri) {
        String fetchTokenUri = "/oauth/token";
        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("grant_type", "authorization_code");
        formData.add("code", code);
        formData.add("redirect_uri", redirectUri);
        formData.add("client_id", KAKAO_REST_API_KEY);
        formData.add("client_secret", KAKAO_CLIENT_SECRET);
        WebClient.ResponseSpec rawResponse = kakaoAuthWebClient.post()
                .uri(fetchTokenUri)
                .header(HttpHeaders.CONTENT_TYPE, "application/x-www-form-urlencoded;charset=utf-8")
                .body(BodyInserters.fromFormData(formData))
                .retrieve();
        return externalApiResponseHandler.handleResponse(rawResponse, JsonNode.class);
    }






    public KakaoApiClient(WebClient kakaoAuthWebClient,
                          WebClient kakaoApiWebClient,
                          ExternalApiResponseHandler externalApiResponseHandler){
        this.kakaoAuthWebClient = kakaoAuthWebClient;
        this.kakaoApiWebClient = kakaoApiWebClient;
        this.externalApiResponseHandler = externalApiResponseHandler;
    }
}
