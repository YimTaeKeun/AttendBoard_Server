package com.ytk.project.AttendBoard.domain.attendance.dto;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.ytk.project.AttendBoard.domain.attendance.entity.CheckInOutType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalTime;

public class FlexibleCommuteDTOs {

    public record FlexibleCommuteDTO(
            @JsonPropertyDescription("TodayCheckInOut 엔티티의 id (pk) 입니다. 엔티티 삭제 등에 사용됩니다.")
            Long todayCheckInOutId,
            @JsonPropertyDescription("유동적 등하원 날짜 정보를 나타냅니다.")
            LocalDate date,
            @JsonPropertyDescription("등원 시간인지, 하원 시간인지를 나타냅니다. CHECKIN은 등원을, CHECKOUT은 하원을 의미합니다.")
            CheckInOutType checkInOutType,
            @JsonPropertyDescription("임시적으로 변경된 등하원 시간을 의미합니다.")
            LocalTime time
    ){}

    public record FlxComRequestDTO(
            @Schema(description = "등/하원을 등록할 아이의 id 입니다.")
            Long childId,
            @Schema(description = "유동적 등하원 날짜 정보를 나타냅니다.")
            LocalDate date,
            @Schema(description = "등/하원 종류를 의미합니다.")
            CheckInOutType checkInOutType,
            @Schema(description = "등/하원 시간을 의미합니다.")
            LocalTime time
    ){}
}
