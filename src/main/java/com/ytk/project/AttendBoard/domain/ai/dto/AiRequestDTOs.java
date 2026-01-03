package com.ytk.project.AttendBoard.domain.ai.dto;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.ytk.project.AttendBoard.domain.attendance.entity.DayOfTheWeek;

import java.time.LocalDate;
import java.time.LocalTime;

public class AiRequestDTOs {

    public record SearchChildrenByNameDto(
            @JsonPropertyDescription("찾고자 하는 아이 이름을 의미합니다.")
            String name
    ){}

    public record SearchChildByIdDto(
            @JsonPropertyDescription("Child 인스턴스의 id (pk) 값입니다.")
            Long childId
    ){}

    public record RegisterChildDto(
            @JsonPropertyDescription("등록하고자 하는 아이 이름을 의미합니다.")
            String name
    ){}

    public record RegisterOrChangeCheckInOutDto(
            @JsonPropertyDescription("등록/변경 하고자 하는 Child 엔티티의 Id (pk) 입니다.")
            Long childId,
            @JsonPropertyDescription("등록/변경 하고자 하는 요일을 의미합니다.")
            DayOfTheWeek dayOfTheWeek,
            @JsonPropertyDescription("등원 시간을 변경하고자 한다면 해당 필드를 사용합니다. checkInTime, checkOutTime 둘 중 하나의 필드는" +
                    "null일 수 있으며, 둘 다 null이면 안됩니다.")
            LocalTime checkInTime,
            @JsonPropertyDescription("하원 시간을 변경하고자 한다면 해당 필드를 사용합니다. checkInTime, checkOutTime 둘 중 하나의 필드는" +
                    "null일 수 있으며, 둘 다 null이면 안됩니다.")
            LocalTime checkOutTime
    ){}

    public record RegisterAbsenceDto(
            @JsonPropertyDescription("Child 엔티티의 Id (pk) 입니다.")
            Long childId,
            @JsonPropertyDescription("결석 시작 날짜 입니다.")
            LocalDate startDate,
            @JsonPropertyDescription("결석 마지막 날짜 입니다.")
            LocalDate endDate,
            @JsonPropertyDescription("결석 사유입니다. 없으면 빈 문자열로 대신하십시오.")
            String memo
    ){}

    public record DeleteAbsence(
            @JsonPropertyDescription("삭제하고자 하는 Absence 엔티티의 Id를 의미합니다.")
            Long absenceId
    ){}
}
