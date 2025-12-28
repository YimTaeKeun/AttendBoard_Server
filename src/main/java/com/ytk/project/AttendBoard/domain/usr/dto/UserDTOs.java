package com.ytk.project.AttendBoard.domain.usr.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.ytk.project.AttendBoard.domain.center.entity.Center;
import com.ytk.project.AttendBoard.domain.usr.entity.UserRole;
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
            Center center
    ){}

    public record saveUserDTO(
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
    public record responseUserDTO(
            Long userId,
            UserRole role,
            String username,
            String registerService,
            String centerName // 소속된 센터 이름
    ){}
}
