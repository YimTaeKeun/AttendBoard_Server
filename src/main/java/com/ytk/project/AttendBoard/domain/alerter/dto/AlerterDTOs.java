package com.ytk.project.AttendBoard.domain.alerter.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public class AlerterDTOs {
    public record FCMTokenRequestDto(
            @Schema(description = "FCM 토큰")
            String token,
            @Schema(description = "앱을 사용하고 있는 핸드폰 모델명")
            String deviceType
    ) {}
}
