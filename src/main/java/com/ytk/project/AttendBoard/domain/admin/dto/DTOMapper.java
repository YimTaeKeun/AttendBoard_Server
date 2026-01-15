package com.ytk.project.AttendBoard.domain.admin.dto;

import com.ytk.project.AttendBoard.domain.admin.entity.RequestMessage;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DTOMapper {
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
}
