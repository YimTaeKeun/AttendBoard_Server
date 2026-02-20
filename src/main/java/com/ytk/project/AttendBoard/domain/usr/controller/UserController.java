package com.ytk.project.AttendBoard.domain.usr.controller;

import com.ytk.project.AttendBoard.domain.usr.dto.UserDTOs;
import com.ytk.project.AttendBoard.domain.usr.dto.UserMapper;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import com.ytk.project.AttendBoard.domain.usr.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/user")
@Tag(name = "유저", description = "유저와 관련된 모든 API")
public class UserController {
    private final UserService userService;
    private final UserMapper mapper;

    @Operation(
            summary = "현재 로그인 된 사용자 정보 가져오기",
            description = "현재 로그인 된 사용자 정보를 가져옵니다. AccessToken은 필수입니다."
    )
    @GetMapping("/me")
    public ResponseEntity<UserDTOs.UserServiceResponse> getLoginUser(){
        User loginUser = userService.getLoginUser();
        UserDTOs.UserServiceResponse responseDto = mapper.toServiceDto(loginUser);
        return ResponseEntity.ok(responseDto);
    }

    @Operation(
            summary = "관리자에 의한 유저 권한 변경",
            description = "유저 권한을 변경합니다. 관리자 이상의 권한을 가진 사람만 API 접근 가능합니다.",
            responses = {@ApiResponse(responseCode = "201")}
    )
    @PutMapping("/change-role")
    public ResponseEntity<UserDTOs.ResponseUserDTO> changeUserRole(@RequestBody UserDTOs.ChangeUserRoleDTO dto){
        User responseRaw = userService.changeRole(dto.userId(), dto.role());
        UserDTOs.ResponseUserDTO responseDto = mapper.toResponseDto(responseRaw);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @Operation(
            summary = "유저 소속 센터 등록/변경",
            description = "유저가 소속된 센터를 등록/변경 합니다. 소속 센터 변경 시 관리자의 승인이 필요합니다.",
            responses = {@ApiResponse(responseCode = "201")}
    )
    @PostMapping("/center")
    public ResponseEntity<UserDTOs.ResponseUserDTO> uploadCenterInfo(@RequestBody UserDTOs.RegisterCenterDTO dto){
        User responseRaw = userService.registerOrChangeCenter(dto.centerId());
        UserDTOs.ResponseUserDTO responseDto = mapper.toResponseDto(responseRaw);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @Operation(
            summary = "ADMIN에 의한 강제 사용자 삭제",
            description = "사용자를 삭제합니다. 관리자 이상의 권한을 가진 사람만 API 접근 가능합니다.",
            responses = {@ApiResponse(responseCode = "204")}
    )
    @DeleteMapping("/{userId}")
    public ResponseEntity<?> deleteUser(@PathVariable Long userId){
        userService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "본인 회원탈퇴",
            description = "현재 로그인 된 유저를 삭제 처리합니다.",
            responses = {@ApiResponse(responseCode = "204")}
    )
    @DeleteMapping("/me")
    public ResponseEntity<?> deleteMe(){
        userService.deleteUser();
        return ResponseEntity.noContent().build();
    }

}
