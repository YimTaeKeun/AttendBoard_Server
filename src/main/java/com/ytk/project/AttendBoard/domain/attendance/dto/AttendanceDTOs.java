package com.ytk.project.AttendBoard.domain.attendance.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.ytk.project.AttendBoard.domain.attendance.entity.DayOfTheWeek;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.NonNull;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AttendanceDTOs {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ChildDTO(
            @JsonPropertyDescription("Child 엔티티의 Id (pk) 값을 의미합니다.")
            Long id,
            @JsonPropertyDescription("아이의 이름을 의미합니다.")
            String name
    ){}

    public record CommuteTimeDTO(
            @JsonPropertyDescription("등원 시간의 주인인 아이의 정보를 나타냅니다.")
            ChildDTO child,
            @JsonPropertyDescription("요일별 하원 시간표를 타나냅니다.")
            List<DayCommuteTimeDTO> commuteTimes
    ){}

    public record DayCommuteTimeDTO(
            @JsonPropertyDescription("등하원 요일 정보를 나타냅니다.")
            DayOfTheWeek dayOfWeek,
            @JsonPropertyDescription("등원 시간을 나타냅니다.")
            LocalTime checkInTime,
            @JsonPropertyDescription("하원 시간을 나타냅니다.")
            LocalTime checkOutTime
    ){}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record AbsenceDTO(
            @JsonPropertyDescription("Child 엔티티의 Id (pk) 값을 의미합니다.")
            Long childId,
            @JsonPropertyDescription("아이의 이름을 의미합니다.")
            String name,
            @JsonPropertyDescription("Absence 엔티티의 Id (pk) 값을 의미합니다.")
            Long absenceId,
            @JsonPropertyDescription("결석 시작 날짜를 의미합니다.")
            LocalDate startDate,
            @JsonPropertyDescription("결석 마지막 날짜를 의미합니다.")
            LocalDate endDate,
            @JsonPropertyDescription("결석 사유를 의미합니다.")
            String memo

    ){}

    public record CheckInOutDTO(
            @JsonPropertyDescription("아이")
            ChildDTO child,
            @JsonPropertyDescription("등원 시간")
            LocalTime checkInTime,
            @JsonPropertyDescription("하원 시간")
            LocalTime checkOutTime
    ){}

    public record ScheduleRequestDTo(
            @NonNull
            @NotNull
            @Schema(description = "요일")
            DayOfTheWeek dayOfTheWeek,
            @Schema(description = "등원 시간")
            LocalTime checkInTime,
            @Schema(description = "하원 시간")
            LocalTime checkOutTime
    ){}
}
