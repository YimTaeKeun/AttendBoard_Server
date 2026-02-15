package com.ytk.project.AttendBoard.domain.alerter.controller;

import com.ytk.project.AttendBoard.domain.alerter.dto.AlerterDTOs;
import com.ytk.project.AttendBoard.domain.alerter.service.FCMService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/alerter")
@RequiredArgsConstructor
@Tag(
        name = "알림"
)
public class AlerterController {

    private final FCMService fcmService;

    @PostMapping("/fcm")
    @Operation(
            summary = "FCM 토큰 등록",
            description = "FCM 토큰 등록",
            responses = {@ApiResponse(responseCode = "201")}
    )
    public ResponseEntity<?> registerFCM(@RequestBody AlerterDTOs.FCMTokenRequestDto dto){
        fcmService.registerOrChangeFCMToken(dto.token(), dto.deviceType());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
