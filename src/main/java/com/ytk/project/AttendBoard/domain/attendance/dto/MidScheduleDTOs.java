package com.ytk.project.AttendBoard.domain.attendance.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.ytk.project.AttendBoard.domain.attendance.entity.DayOfTheWeek;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalTime;
import java.util.List;

public class MidScheduleDTOs {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record MidScheduleDTO(
            @JsonPropertyDescription("조회된 MidSchedule 엔티티의 id (pk)값입니다.")
            Long midScheduleId,
            @JsonPropertyDescription("요일 정보를 의미합니다.")
            DayOfTheWeek dayOfTheWeek,
            @JsonPropertyDescription("중간 스케줄 시작 시간을 의미합니다.")
            LocalTime fixedScheduleStartTime,
            @JsonPropertyDescription("중간 스케줄 마무리 뒤, 센터로 재등원 하는 시간을 의미합니다.")
            LocalTime fixedScheduleEndTime
    ){}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record MidScheduleListDTO(
            @JsonPropertyDescription("조회된 아이에 관한 정보입니다.")
            AttendanceDTOs.ChildDTO childDTO,
            @JsonPropertyDescription("조회된 중간 스케줄 리스트입니다.")
            List<MidScheduleDTO> schedules
    ){}

    public record MidScheduleRequestDTO(
            @Schema(description = "요일")
            DayOfTheWeek dayOfTheWeek,
            @Schema(description = "시작 시간")
            LocalTime startTime,
            @Schema(description = "종료 시간 (재등원 시간)")
            LocalTime endTime,
            @Schema(description = "메모")
            String memo
    ){}
}
