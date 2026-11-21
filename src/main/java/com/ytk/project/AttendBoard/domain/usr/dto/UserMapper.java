package com.ytk.project.AttendBoard.domain.usr.dto;

import com.ytk.project.AttendBoard.domain.center.entity.Center;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserMapper {
    public UserDTOs.ResponseUserDTO toResponseDto(User user) {
        Center center = user.getCenter();
        return UserDTOs.ResponseUserDTO.builder()
                .userId(user.getId())
                .role(user.getRole())
                .registerService(user.getRegisterService())
                .username(user.getUsername())
                .centerInfo((center != null) ? UserDTOs.UserCenterDTO.builder()
                        .id(center.getId())
                        .centerName(center.getCenterName())
                        .build() : null)
                .build();
    }

    public List<UserDTOs.ResponseUserDTO> toResponseDto(List<User> users) {
        return users.stream().map(this::toResponseDto).toList();
    }

    public UserDTOs.UserServiceResponse toServiceDto(User user){
        Center center = user.getCenter();
        return UserDTOs.UserServiceResponse.builder()
                .id(user.getId())
                .role(user.getRole())
                .username(user.getUsername())
                .registerService(user.getRegisterService())
                .socialUniqueId(user.getSocialUniqueId())
                .centerInfo((center != null) ? UserDTOs.UserCenterDTO.builder()
                        .id(center.getId())
                        .centerName(center.getCenterName())
                        .build() : null
                )
                .build();
    }

    public User toEntity(UserDTOs.SaveUserDTO dto) {
        return new User(
                dto.role(),
                dto.username(),
                dto.socialUniqueId(),
                dto.registerService()
        );
    }
}
