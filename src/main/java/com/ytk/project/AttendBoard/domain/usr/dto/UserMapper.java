package com.ytk.project.AttendBoard.domain.usr.dto;

import com.ytk.project.AttendBoard.domain.auth.dto.AuthDTOs;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserDTOs.responseUserDTO toResponseDto(User user) {
        return UserDTOs.responseUserDTO.builder()
                .userId(user.getId())
                .registerService(user.getRegisterService())
                .username(user.getUsername())
                .centerName(user.getCenter().getCenterName())
                .build();
    }

    public UserDTOs.UserServiceResponse toServiceDto(User user){
        return UserDTOs.UserServiceResponse.builder()
                .id(user.getId())
                .role(user.getRole())
                .username(user.getUsername())
                .registerService(user.getRegisterService())
                .socialUniqueId(user.getSocialUniqueId())
                .center(user.getCenter())
                .build();
    }

    public User toEntity(UserDTOs.saveUserDTO dto) {
        return new User(
                dto.role(),
                dto.username(),
                dto.socialUniqueId(),
                dto.registerService()
        );
    }
}
