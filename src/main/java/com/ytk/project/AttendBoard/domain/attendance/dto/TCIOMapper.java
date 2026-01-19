package com.ytk.project.AttendBoard.domain.attendance.dto;

import com.ytk.project.AttendBoard.domain.attendance.entity.TodayCheckInOut;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TCIOMapper {
    public FlexibleCommuteDTOs.FlexibleCommuteDTO toDTO(TodayCheckInOut entity) {
        return new FlexibleCommuteDTOs.FlexibleCommuteDTO(
                entity.getId(),
                entity.getCheckDate(),
                entity.getCheckInOutType(),
                entity.getCheckTime()
        );
    }

    public List<FlexibleCommuteDTOs.FlexibleCommuteDTO> toDTO(List<TodayCheckInOut> entityList) {
        return entityList.stream().map(this::toDTO).toList();
    }
}
