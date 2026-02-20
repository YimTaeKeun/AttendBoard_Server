package com.ytk.project.AttendBoard.domain.admin.controller;

import com.ytk.project.AttendBoard.domain.admin.dto.AdminDTOs;
import com.ytk.project.AttendBoard.domain.admin.dto.DTOMapper;
import com.ytk.project.AttendBoard.domain.admin.entity.RequestMessage;
import com.ytk.project.AttendBoard.domain.admin.service.AdminService;
import com.ytk.project.AttendBoard.domain.usr.dto.UserDTOs;
import com.ytk.project.AttendBoard.domain.usr.dto.UserMapper;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import com.ytk.project.AttendBoard.global.exception.BadRequestException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin")
@Tag(name = "관리자 API", description = "관리자와 관련된 API")
public class AdminController {
    private final AdminService adminService;
    private final DTOMapper mapper;

    @Operation(
            summary = "관리자에게 요청",
            description = "관리자에게 권한 변경 요청등을 할 때 사용하는 API입니다."
    )
    @PostMapping("/request")
    public ResponseEntity<AdminDTOs.ReqMessageResponseDTO> registerRM(
            @RequestBody AdminDTOs.RegisterRMDto dto
    ){
        RequestMessage responseRaw = adminService.registerRM(dto.requestType(), dto.userId(), dto.memo());
        AdminDTOs.ReqMessageResponseDTO response = mapper.toRMDto(responseRaw);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "요청 메시지 상태 수정",
            description = "관리자에 의해 요청 메시지 상태를 수정합니다."
    )
    @PutMapping("/request/{rmId}")
    public ResponseEntity<AdminDTOs.ReqMessageResponseDTO> updateRM(
            @PathVariable Long rmId,
            @RequestBody AdminDTOs.UpdateRMDto dto
    ){
        RequestMessage responseRaw = adminService.changeStatus(rmId, dto.status(), dto.memo());
        AdminDTOs.ReqMessageResponseDTO response = mapper.toRMDto(responseRaw);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "요청 메시지 모두 보기",
            description = "관리자에게 확인된 요청메시지를 모두 확인합니다."
    )
    @GetMapping("/request")
    public ResponseEntity<List<AdminDTOs.ShortReqMessageDTO>> requestRM(){
        List<RequestMessage> responseRaw = adminService.getAllRequestMessage();
        List<AdminDTOs.ShortReqMessageDTO> response = mapper.toShortRMDto(responseRaw);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "모든 유저를 가져옵니다.",
            description = "모든 유저 정보를 가져옵니다."
    )
    @GetMapping("/users")
    public ResponseEntity<List<UserDTOs.ResponseUserDTO>> getAllUsers(){
        List<User> responseRaw = adminService.getAllUser();
        List<UserDTOs.ResponseUserDTO> response = mapper.toUserDto(responseRaw);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "유저 설정 변경"
    )
    @PutMapping("/user/change")
    public ResponseEntity<UserDTOs.ResponseUserDTO> changeUserCenter(
            @RequestBody AdminDTOs.UpdateUserInfoDTO dto
            ){
        if(dto.userId() == null) throw new BadRequestException("유저 아이디 필요");

        User responseRaw = adminService.changeUserInfo(dto.userId(), dto.username(), dto.centerId(), dto.role());
        UserDTOs.ResponseUserDTO response = mapper.toUserDto(responseRaw);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

}
