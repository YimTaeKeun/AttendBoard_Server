package com.ytk.project.AttendBoard.domain.center.dto;

import com.ytk.project.AttendBoard.domain.center.entity.Center;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CenterMapper {

    public CenterDTOs.CenterDTO toDTO(Center center){
        return new CenterDTOs.CenterDTO(center.getId(), center.getCenterName(), center.getCenterAddress());
    }

    public List<CenterDTOs.CenterDTO> toDTO(List<Center> centers){
        return centers.stream().map(this::toDTO).toList();
    }
}
