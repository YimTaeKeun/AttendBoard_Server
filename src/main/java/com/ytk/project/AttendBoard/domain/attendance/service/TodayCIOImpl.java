package com.ytk.project.AttendBoard.domain.attendance.service;

import com.ytk.project.AttendBoard.domain.attendance.dto.AttendanceDTOs;
import com.ytk.project.AttendBoard.domain.attendance.dto.FlexibleCommuteDTOs;
import com.ytk.project.AttendBoard.domain.attendance.entity.*;
import com.ytk.project.AttendBoard.domain.attendance.repository.ChildRepository;
import com.ytk.project.AttendBoard.domain.attendance.repository.CommuteTimesRepository;
import com.ytk.project.AttendBoard.domain.attendance.repository.TodayCheckInOutRepository;
import com.ytk.project.AttendBoard.domain.center.entity.Center;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import com.ytk.project.AttendBoard.domain.usr.service.UserService;
import com.ytk.project.AttendBoard.global.exception.ObjectNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TodayCIOImpl implements TodayCheckIOService {
    private final TodayCheckInOutRepository tCioRepo;
    private final ChildRepository childRepo;
    private final UserService userService;

    @Override
    public List<FlexibleCommuteDTOs.FlexibleCommuteDTO> getFlexibleCommuteTime(Long childId, LocalDate date) {
        if(date == null) date = LocalDate.now();
        List<TodayCheckInOut> flexibleCommuteTimes = tCioRepo.findAllByCheckDateIsAndChild_Id(date, childId);
        if(flexibleCommuteTimes.isEmpty()) return new ArrayList<>();

        return flexibleCommuteTimes.stream().map(tci ->
                new FlexibleCommuteDTOs.FlexibleCommuteDTO(
                        tci.getId(),
                        tci.getCheckDate(),
                        tci.getCheckInOutType(),
                        tci.getCheckTime()
                )
        ).toList();
    }

    @Override
    public FlexibleCommuteDTOs.FlexibleCommuteDTO registerOrChangeFlexibleCommuteTime(Long childId, LocalDate date, CheckInOutType type, LocalTime time) {
        if(date == null) date = LocalDate.now();
        TodayCheckInOut tCio = findModifiableFlexibleCommuteTime(childId, date, type);
        Child child = findChildById(childId);
        if(tCio == null) tCio = new TodayCheckInOut(child); // not persist
        tCio.setCheckDate(date);
        tCio.setCheckInOutType(type);
        tCio.setCheckTime(time);
        TodayCheckInOut saved = tCioRepo.save(tCio);// 객체 저장

        return new FlexibleCommuteDTOs.FlexibleCommuteDTO(
                tCio.getId(),
                tCio.getCheckDate(),
                tCio.getCheckInOutType(),
                tCio.getCheckTime()
        );
    }

    @Override
    public void deleteFlexibleCommuteTime(Long tCioId) {
        tCioRepo.deleteById(tCioId);
    }


    /**
     * 등록된 유동적 스케줄 중, 요청 스케줄과 겹치는 스케줄이 있는지 확인합니\다. 겹치면 해당 객체를 수정합니다.
     * null 반환 시 겹치는 객체가 없는 것입니다.
     * */
    private TodayCheckInOut findModifiableFlexibleCommuteTime(Long childId, LocalDate date, CheckInOutType type) {
        return tCioRepo.findByCheckDateAndChild_IdAndCheckInOutType(date, childId, type);
    }

    public Child findChildById(Long childId){
        return childRepo.findById(childId).orElseThrow(() -> new ObjectNotFoundException("NOT FOUND"));
    }


    public Center getCenter(){
        // 선생 유저 가져옴
        User authenticatedUser = userService.getAuthenticatedUser();
        return authenticatedUser.getCenter();
    }
}
