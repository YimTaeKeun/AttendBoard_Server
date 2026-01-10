package com.ytk.project.AttendBoard.domain.auth.controller;

import com.ytk.project.AttendBoard.domain.auth.dto.AuthDTOs;
import com.ytk.project.AttendBoard.domain.auth.service.LoginRegisterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "로그인/회원가입/토큰 발급", description = "로그인/회원가입/토큰 발급을 처리하는 API입니다.")
public class AuthController {
    private final LoginRegisterService service;

    @Operation(
            summary = "로그인/회원가입",
            description = "사용자 로그인/회원가입을 처리합니다."
    )
    @PostMapping("/login")
    public ResponseEntity<AuthDTOs.AuthResponse> loginOrRegister(@RequestBody AuthDTOs.SocialLoginRequest dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.loginOrRegister(dto));
    }

    @SecurityRequirements
    @Operation(
            summary = "토큰 리프레시",
            description = "사용자 토큰을 리프레시 합니다."
    )
    @PostMapping("/refresh")
    public ResponseEntity<AuthDTOs.AuthResponse> refresh(@RequestBody AuthDTOs.RefreshRequestDto dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.refreshToken(dto.refreshToken()));
    }

    @Operation(
            summary = "로그아웃 (토큰 만료)",
            description = "사용자 로그아웃을 처리위해 리프레시 토큰을 만료시킵니다."
    )
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody AuthDTOs.LogoutRequestDto dto){
        service.logout(dto.refreshToken());
        return ResponseEntity.ok().build();
    }
}
