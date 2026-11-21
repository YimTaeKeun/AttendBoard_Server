package com.ytk.project.AttendBoard.domain.attendance.service;

import com.ytk.project.AttendBoard.domain.attendance.dto.FlexibleCommuteDTOs;
import com.ytk.project.AttendBoard.domain.attendance.entity.CheckInOutType;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * 해당 인터페이스는 오늘 날짜의 유동적 등하원 시간을 설정하도록 합니다.
 * */
public interface TodayCheckIOService {

    // 1. 특정 아이의 특정 날짜의 유동적 등하원 시간을 가져옵니다.
    List<FlexibleCommuteDTOs.FlexibleCommuteDTO> getFlexibleCommuteTime(Long childId, LocalDate date);

    // 2. 특정 아이의 특정 날짜의 등원/하원 시간을 조정(등록/수정)합니다.
    FlexibleCommuteDTOs.FlexibleCommuteDTO registerOrChangeFlexibleCommuteTime(Long childId,
                                                                               LocalDate date,
                                                                               CheckInOutType type,
                                                                               LocalTime time);

    // 3. 오늘 날짜의 등하원 시간을 삭제처리합니다.
    void deleteFlexibleCommuteTime(Long tCioId);

}
