package com.ytk.project.AttendBoard.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebConfig {
    private static final String KAKAO_API_BASE_URL = "https://kapi.kakao.com";
    private static final String KAKAO_AUTH_API_BASE_URL = "https://kauth.kakao.com";

    @Bean
    public WebClient kakaoApiWebClient(){
        return WebClient.builder()
                .baseUrl(KAKAO_API_BASE_URL)
                .build();
    }

    @Bean
    public WebClient kakaoAuthWebClient(){
        return WebClient.builder()
                .baseUrl(KAKAO_AUTH_API_BASE_URL)
                .build();
    }


}
