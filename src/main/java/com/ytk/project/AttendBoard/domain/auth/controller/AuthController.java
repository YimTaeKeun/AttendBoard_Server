package com.ytk.project.AttendBoard.domain.auth.controller;

import com.ytk.project.AttendBoard.domain.auth.dto.AuthDTOs;
import com.ytk.project.AttendBoard.domain.auth.service.LoginRegisterService;
import io.swagger.v3.oas.annotations.Operation;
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
public class AuthController {
    private final LoginRegisterService service;

    @Operation(description = "사용자 로그인/회원가입을 처리합니다.")
    @PostMapping("/login")
    public ResponseEntity<AuthDTOs.AuthResponse> loginOrRegister(@RequestBody AuthDTOs.SocialLoginRequest dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.loginOrRegister(dto));
    }
}
