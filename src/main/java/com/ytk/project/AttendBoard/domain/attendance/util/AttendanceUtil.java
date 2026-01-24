package com.ytk.project.AttendBoard.domain.attendance.util;

import com.ytk.project.AttendBoard.domain.attendance.entity.Child;
import com.ytk.project.AttendBoard.domain.attendance.entity.DayOfTheWeek;
import com.ytk.project.AttendBoard.domain.center.entity.Center;
import com.ytk.project.AttendBoard.domain.usr.service.UserService;
import com.ytk.project.AttendBoard.global.exception.BadRequestException;
import com.ytk.project.AttendBoard.global.exception.Forbidden;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * 서비스 개발에 유용하게 쓰이는 도구들 모음입니다.
 * */
@Component
@RequiredArgsConstructor
public class AttendanceUtil {
    private final UserService userService;


    public Center getAffiliatedCenter(){
        // 선생 유저 가져옴
        return userService.getUsersCenter();
    }

    public DayOfTheWeek getDayOfTheWeek(LocalDate date){
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        return switch (dayOfWeek) {
            case MONDAY -> DayOfTheWeek.MONDAY;
            case TUESDAY -> DayOfTheWeek.TUESDAY;
            case WEDNESDAY -> DayOfTheWeek.WEDNESDAY;
            case THURSDAY -> DayOfTheWeek.THURSDAY;
            case FRIDAY -> DayOfTheWeek.FRIDAY;
            default -> throw new BadRequestException("센터 운영 기간이 아닙니다.");
        };
    }

    public void validateAffiliatedCenterWithChild(Child child){
        if(!child.getCenter().getId().equals(getAffiliatedCenter().getId())) throw new Forbidden("제 3자에 의한 접근");
    }
}
