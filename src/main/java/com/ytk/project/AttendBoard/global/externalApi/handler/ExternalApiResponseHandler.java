package com.ytk.project.AttendBoard.global.externalApi.handler;

import com.ytk.project.AttendBoard.global.exception.BadRequestException;
import com.ytk.project.AttendBoard.global.exception.ExternalServerException;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * 외부 API와의 통신 시 에러가 발생할 경우 응답 결과를 전달해주는 역할을 합니다.
 * */
@Component
public class ExternalApiResponseHandler {
    /**
     * 예외 처리 후, 특정 타입 형식으로 반환을 합니다.
     * */
    public <T> T handleResponse(WebClient.ResponseSpec response, Class<T> responseType){
        // bodyToMono는 Mono<JsonNode>를 반환하는데, 우리가 최종적으로 반환해야하는 것은 에러를 담은 Mono.error이므로 flatMap을 사용함
        return response
                // 400 번대 오류인경우, API 사용자의 요청이 잘못된 것이므로 BadReq를 반환합니다.
                .onStatus(HttpStatusCode::is4xxClientError, resp ->
                        resp.bodyToMono(String.class)
                                .defaultIfEmpty("")
                                .map(body -> new BadRequestException(resp.statusCode().value() + ": " + body)))
                // 500 번대 오류인 경우, 외부 API 서버의 오류로 판단합니다.
                .onStatus(HttpStatusCode::is5xxServerError, resp ->
                        resp.bodyToMono(String.class)
                                .defaultIfEmpty("")
                                .map(body -> new ExternalServerException(resp.statusCode().value() + ": " + body)))
                .bodyToMono(responseType).block();
    }
}
