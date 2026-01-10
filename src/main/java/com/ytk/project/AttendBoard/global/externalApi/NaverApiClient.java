package com.ytk.project.AttendBoard.global.externalApi;

import com.fasterxml.jackson.databind.JsonNode;
import com.ytk.project.AttendBoard.global.externalApi.handler.ExternalApiResponseHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@Slf4j
public class NaverApiClient {

    private final WebClient naverApiWebClient;
    private final WebClient naverAuthWebClient;
    private final ExternalApiResponseHandler externalApiResponseHandler;

    @Value("${NAVER_CLIENT_ID}")
    private String clientId;

    @Value("${NAVER_CLIENT_SECRET}")
    private String clientSecret;

    public JsonNode getToken(String code, String redirectUri) {
        String fetchTokenUri = "/token";
        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("grant_type", "authorization_code");
        formData.add("code", code);
        formData.add("redirect_uri", redirectUri);
        formData.add("client_id", clientId);
        formData.add("client_secret", clientSecret);
        formData.add("state", "STATE_STRING");
        WebClient.ResponseSpec a = naverAuthWebClient.post()
                .uri(fetchTokenUri)
                .body(BodyInserters.fromFormData(formData))
                .retrieve();
        return externalApiResponseHandler.handleResponse(a, JsonNode.class);
    }

    public JsonNode fetchUserInfo(String accessToken) {
        String fetchUserInfoUri = "/v1/nid/me";
        WebClient.ResponseSpec response = naverApiWebClient.get()
                .uri(fetchUserInfoUri)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve();
        return externalApiResponseHandler.handleResponse(response, JsonNode.class);
    }


    public NaverApiClient(
            WebClient naverApiWebClient,
            WebClient naverAuthWebClient,
            ExternalApiResponseHandler externalApiResponseHandler
    ) {
        this.naverApiWebClient = naverApiWebClient;
        this.naverAuthWebClient = naverAuthWebClient;
        this.externalApiResponseHandler = externalApiResponseHandler;
    }
}
