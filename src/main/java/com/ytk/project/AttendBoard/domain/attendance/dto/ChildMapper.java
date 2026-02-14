package com.ytk.project.AttendBoard.domain.attendance.dto;

import com.ytk.project.AttendBoard.domain.attendance.entity.Absence;
import com.ytk.project.AttendBoard.domain.attendance.entity.Child;
import com.ytk.project.AttendBoard.domain.attendance.entity.CommuteTimes;
import com.ytk.project.AttendBoard.domain.attendance.entity.MidSchedule;
import com.ytk.project.AttendBoard.domain.center.dto.CenterDTOs;
import com.ytk.project.AttendBoard.domain.center.entity.Center;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 매핑 클래스
 * */
@Component
public class ChildMapper {
    public AttendanceDTOs.ChildDTO toChildDto(Child child){
        return new AttendanceDTOs.ChildDTO(
                child.getId(),
                child.getChildName()
        );
    }

    public List<AttendanceDTOs.ChildDTO> toChildDto(List<Child> children){
        return children.stream().map(this::toChildDto).toList();
    }

    public AttendanceDTOs.AbsenceDTO toAbsDto(Absence absence){
        Child child = absence.getChild();
        return new AttendanceDTOs.AbsenceDTO(
                child.getId(),
                child.getChildName(),
                absence.getId(),
                absence.getStartDate(),
                absence.getEndDate(),
                absence.getReason()
        );
    }

    public List<AttendanceDTOs.AbsenceDTO> toAbsDto(List<Absence> absences){
        return absences.stream().map(this::toAbsDto).toList();
    }

    public AttendanceDTOs.CommuteTimeDTO toCoMuDto(Child child){
        return new AttendanceDTOs.CommuteTimeDTO(
                toChildDto(child),
                toDayCommuteTimeDto(child.getCommuteTimes())
        );
    }

    public List<AttendanceDTOs.CommuteTimeDTO> toCoMuDto(List<Child> children){
        return children.stream().map(this::toCoMuDto).toList();
    }

    public AttendanceDTOs.DayCommuteTimeDTO toDayCommuteTimeDto(CommuteTimes commuteTimes){
        return new AttendanceDTOs.DayCommuteTimeDTO(
                commuteTimes.getDayOfTheWeek(),
                commuteTimes.getCheckInTime(),
                commuteTimes.getCheckOutTime()
        );
    }

    public List<AttendanceDTOs.DayCommuteTimeDTO> toDayCommuteTimeDto(List<CommuteTimes> commuteTimes){
        return commuteTimes.stream().map(this::toDayCommuteTimeDto).toList();
    }

    public AttendanceDTOs.ChildDetailDTO toChildDetailDto(Child child, List<Absence> absences, List<MidSchedule> midSchedules){
        Center center = child.getCenter();

        return new AttendanceDTOs.ChildDetailDTO(
                child.getId(),
                child.getChildName(),
                new CenterDTOs.CenterDTO(
                        center.getId(),
                        center.getCenterName(),
                        center.getCenterAddress()
                ),
                toAbsDto(absences),
                toCoMuDto(child),
                toMidScheduleDto(child, midSchedules)
        );
    }

    public MidScheduleDTOs.MidScheduleListDTO toMidScheduleDto(Child child, List<MidSchedule> midSchedules){
        return new MidScheduleDTOs.MidScheduleListDTO(
                toChildDto(child),
                midSchedules.stream().map(this::toMidScheduleDto).toList()
        );
    }

    public MidScheduleDTOs.MidScheduleDTO toMidScheduleDto(MidSchedule midSchedule){
        return new MidScheduleDTOs.MidScheduleDTO(
                midSchedule.getId(),
                midSchedule.getDayOfTheWeek(),
                midSchedule.getFixedScheduleStartTime(),
                midSchedule.getFixedScheduleEndTime()
        );
    }
}
