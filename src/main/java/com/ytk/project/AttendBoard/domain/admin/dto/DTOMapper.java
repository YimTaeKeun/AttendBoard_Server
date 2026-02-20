package com.ytk.project.AttendBoard.domain.admin.dto;

import com.ytk.project.AttendBoard.domain.admin.entity.RequestMessage;
import com.ytk.project.AttendBoard.domain.usr.dto.UserDTOs;
import com.ytk.project.AttendBoard.domain.usr.dto.UserMapper;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DTOMapper {
    private final UserMapper userMapper;

    public AdminDTOs.ReqMessageResponseDTO toRMDto(RequestMessage entity){
        return new AdminDTOs.ReqMessageResponseDTO(
                entity.getId(),
                entity.getRequestType(),
                entity.getRequestStatus(),
                entity.getCreatedDate(),
                entity.getLastModifiedDate(),
                entity.getMemo()
        );
    }

    public List<AdminDTOs.ReqMessageResponseDTO> toRMDto(List<RequestMessage> entities){
        return entities.stream().map(this::toRMDto).toList();
    }

    public AdminDTOs.ShortReqMessageDTO toShortRMDto(RequestMessage entity){
        User user = entity.getRequestUser();
        return new AdminDTOs.ShortReqMessageDTO(
                entity.getId(),
                entity.getRequestType(),
                entity.getRequestStatus(),
                new AdminDTOs.UserInfoDTO(user.getId(), user.getUsername())
        );
    }

    public List<AdminDTOs.ShortReqMessageDTO> toShortRMDto(List<RequestMessage> entities){
        return entities.stream().map(this::toShortRMDto).toList();
    }

    public UserDTOs.ResponseUserDTO toUserDto(User user){
        return userMapper.toResponseDto(user);
    }

    public List<UserDTOs.ResponseUserDTO> toUserDto(List<User> user){
        return user.stream().map(this::toUserDto).toList();
    }
}
