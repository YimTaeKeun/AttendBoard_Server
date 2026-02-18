package com.ytk.project.AttendBoard.domain.schedular.util;

import com.ytk.project.AttendBoard.domain.attendance.entity.DayOfTheWeek;
import lombok.experimental.UtilityClass;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@UtilityClass
public class ScheduleTaskHelper {
    /**
     * Task ID 생성
     * @param prefix Task 유형별 prefix (예: MSStart, ATStart)
     * @param dateTime 스케줄 시간
     * @param entityId 대상 엔티티 ID
     */
    public String generateTaskId(String prefix, LocalDateTime dateTime, Long entityId) {
        return String.format(
                "%s_%s_%d",
                prefix,
                dateTime.format(DateTimeFormatter.ISO_DATE_TIME),
                entityId
        );
    }

    /**
     * 특정 시간에서 분을 뺀 LocalDateTime 생성
     */
    public LocalDateTime generateBeforeLocalDateTime(LocalDateTime dateTime, long minute) {
        return dateTime.minusMinutes(minute);
    }

    public LocalDateTime generateBeforeLocalDateTime(LocalTime localTime, long minute) {
        return generateBeforeLocalDateTime(LocalDate.now(), localTime, minute);
    }

    public LocalDateTime generateBeforeLocalDateTime(LocalDate date, LocalTime localTime, long minute) {
        return LocalDateTime.of(date, localTime).minusMinutes(minute);
    }

    public DayOfTheWeek getDayOfTheWeek(LocalDate localDate) {
        return DayOfTheWeek.valueOf(localDate.getDayOfWeek().toString());
    }
}
