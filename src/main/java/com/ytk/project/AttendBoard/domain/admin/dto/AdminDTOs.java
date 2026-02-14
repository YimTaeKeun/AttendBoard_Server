package com.ytk.project.AttendBoard.domain.admin.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.ytk.project.AttendBoard.domain.admin.entity.RequestStatus;
import com.ytk.project.AttendBoard.domain.admin.entity.RequestType;
import com.ytk.project.AttendBoard.domain.usr.entity.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NonNull;

import java.time.LocalDateTime;

public class AdminDTOs {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ReqMessageResponseDTO(
            @Schema(description = "요청 아이디")
            Long id,
            @Schema(description = "요청 종류")
            RequestType requestType,
            @Schema(description = "현재 요청 상태")
            RequestStatus status,
            @Schema(description = "요청 등록 날짜")
            LocalDateTime requestDateTime,
            @Schema(description = "요청 등록/승인/거절 날짜")
            LocalDateTime lastModifiedDateTime,
            @Schema(description = "추가 메모. nullable")
            String memo
    ){}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ShortReqMessageDTO(
            @Schema(description = "요청 아이디")
            Long id,
            @Schema(description = "요청 종류")
            RequestType requestType,
            @Schema(description = "현재 요청 상태")
            RequestStatus status,
            @Schema(description = "요청한 사용자의 정보를 나타냅니다.")
            UserInfoDTO userInfo
    ){}

    public record UserInfoDTO(
            Long id,
            String userName
    ){}

    public record RegisterRMDto(
            @Schema(description = "requestType입니다. CHANGE_ROLE_TO_TEACHER, CHANGE_ROLE_TO_CENTER_DIRECTOR, CHANGE_CENTER_INFO, " +
                    "REGISTER_NEW_CENTER, CHANGE_USER_CENTER 가 있습니다.")
            RequestType requestType,
            @Schema(description = "추가적인 메모를 할 때 사용합니다. nullable")
            String memo,
            @Schema(description = "유저 아이디 입니다.")
            Long userId
    ){}

    public record UpdateRMDto(
            @Schema(description = "변경 타입")
            @NonNull
            RequestStatus status,
            @Schema(description = "추가 메시지 nullable")
            String memo
    ){}

    public record UpdateUserInfoDTO(
            @Schema(description = "변경 유저 id")
            Long userId,
            @Schema(description = "변경 닉네임")
            String username,
            @Schema(description = "변경 요하는 센터 아이디")
            Long centerId,
            @Schema(description = "변경 요하는 UserRole")
            UserRole role
    ){}
}
