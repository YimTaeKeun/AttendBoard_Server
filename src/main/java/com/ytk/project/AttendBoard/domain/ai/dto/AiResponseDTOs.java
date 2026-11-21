package com.ytk.project.AttendBoard.domain.ai.dto;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public class AiResponseDTOs {
    public record Response(
            @JsonPropertyDescription("결과 메시지입니다. 결과 메시지는 선택적이며, null값일 수 있습니다.")
            String responseMessage,
            @JsonPropertyDescription("Tool 실행 결과 객체를 의미합니다. 해당 값을 이용하여 결과 내용을 확인합니다.")
            Object result
    ){}
}
