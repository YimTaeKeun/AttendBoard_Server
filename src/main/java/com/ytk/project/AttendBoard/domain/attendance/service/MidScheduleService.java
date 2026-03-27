package com.ytk.project.AttendBoard.domain.attendance.service;

import com.ytk.project.AttendBoard.domain.attendance.dto.MidScheduleDTOs;
import com.ytk.project.AttendBoard.domain.attendance.entity.DayOfTheWeek;
import com.ytk.project.AttendBoard.domain.attendance.entity.MidSchedule;

import java.time.LocalTime;

/**
 * 중간 스케줄에 의한 재등원 스케줄 관련 서비스
 * */
public interface MidScheduleService {
    // 1.중간 스케줄을 탐색합니다.
    MidScheduleDTOs.MidScheduleListDTO searchMidScheduleByChildId(Long childId);

    // 2. 중간 스케줄을 등록합니다.
    // 해당 시간 대에 스케줄이 있는지 확인
    MidSchedule registerMidSchedule(
            Long childId,
            DayOfTheWeek dayOfTheWeek,
            LocalTime fixedScheduleStartTime,
            LocalTime fixedScheduleEndTime,
            String memo
    );

    // 3. MidSchedule Id를 바탕으로 중간 스케줄을 변경합니다. null 값인 경우 변경이 되지 않습니다.
    MidSchedule changeMidSchedule(
            Long midScheduleId,
            LocalTime fixedScheduleStartTime,
            LocalTime fixedScheduleEndTime,
            String memo
    );


    // 4. MidSchedule Id를 바탕으로 중간 스케줄을 삭제 처리합니다.
    void deleteById(Long id);
}
