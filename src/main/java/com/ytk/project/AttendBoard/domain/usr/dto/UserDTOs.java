package com.ytk.project.AttendBoard.domain.usr.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.ytk.project.AttendBoard.domain.center.dto.CenterDTOs;
import com.ytk.project.AttendBoard.domain.center.entity.Center;
import com.ytk.project.AttendBoard.domain.usr.entity.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

public class UserDTOs {
    /**
     * 서비스까리 통신할 때 교환하는 최소 정보입니다.
     * */
    @Builder
    public record UserServiceResponse(
            Long id,
            UserRole role,
            String username,
            String socialUniqueId,
            String registerService,
            UserCenterDTO centerInfo
    ){}

    @Builder
    public record UserCenterDTO(
            Long id,
            String centerName
    ){}

    public record SaveUserDTO(
            UserRole role,
            String username,
            String socialUniqueId,
            String registerService
    ){}

    /**
     * 사용자에게 표시되는 DTO를 의미합니다.
     * */
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ResponseUserDTO(
            Long userId,
            UserRole role,
            String username,
            String registerService,
            UserCenterDTO centerInfo
    ){}

    public record ChangeUserRoleDTO(
            @Schema(description = "유저 아이디 입니다.")
            Long userId,
            @Schema(description = "ADMIN, ADMIN_TEACHER, TEACHER, CUSTOMER 중에 하나로 변경 가능합니다.")
            UserRole role
    ){}

    public record RegisterCenterDTO(
            @Schema(description = "등록 할 센터의 아이디입니다.")
            Long centerId
    ){}
}
