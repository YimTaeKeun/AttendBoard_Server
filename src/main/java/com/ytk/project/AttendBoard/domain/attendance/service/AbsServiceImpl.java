package com.ytk.project.AttendBoard.domain.attendance.service;

import com.ytk.project.AttendBoard.domain.attendance.dto.AttendanceDTOs;
import com.ytk.project.AttendBoard.domain.attendance.dto.ChildMapper;
import com.ytk.project.AttendBoard.domain.attendance.entity.Absence;
import com.ytk.project.AttendBoard.domain.attendance.entity.Child;
import com.ytk.project.AttendBoard.domain.attendance.entity.CommuteTimes;
import com.ytk.project.AttendBoard.domain.attendance.entity.DayOfTheWeek;
import com.ytk.project.AttendBoard.domain.attendance.repository.*;
import com.ytk.project.AttendBoard.domain.center.entity.Center;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import com.ytk.project.AttendBoard.domain.usr.service.UserService;
import com.ytk.project.AttendBoard.global.authentication.CustomUserDetails;
import com.ytk.project.AttendBoard.global.authentication.CustomUserDetailsService;
import com.ytk.project.AttendBoard.global.exception.ObjectNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AbsServiceImpl implements AbsService {
    // Child 매퍼 클래스
    private final ChildMapper childMapper;
    // 유저 서비스 (로그인 된 선생과 연관된 센터 특정 위해)
    private final UserService userService;

    // 결석 리포지토리
    private final AbsenceRepository absenceRepository;

    // 등하원 시간표 리포지토리
    private final CommuteTimesRepository commuteTimesRepository;

    // 아이들 리포지토리 (& 고정 스케줄)
    private final ChildRepository childRepository;

    @Override
    public List<AttendanceDTOs.ChildDTO> searchChildrenByName(String name) {
        Center center = getCenter();
        List<Child> children =  childRepository.findAllByCenter_IdAndChildNameContaining(
                center.getId(),
                name
        );
        return childMapper.toChildDto(children);
    }

    @Override
    public AttendanceDTOs.ChildDTO findById(Long id) {
        Child child = findChildById(id);
        return childMapper.toChildDto(child);
    }

    @Override
    public AttendanceDTOs.CommuteTimeDTO searchCommuteTimes(Long childId) {
        Child child = findChildById(childId);
        return childMapper.toCoMuDto(child);
    }

    @Override
    public List<AttendanceDTOs.ChildDTO> searchChildrenByCenter() {
        Center center = getCenter();
        List<Child> children =  childRepository.findAllByCenter_Id(
                center.getId()
        );
        return childMapper.toChildDto(children);
    }

    @Override
    public List<AttendanceDTOs.AbsenceDTO> findAllTodayAbsentChildren() {
        List<Absence> absences = absenceRepository.findTodayAbsentChildrenByCenterId(getCenter().getId());
        return childMapper.toAbsDto(absences);
    }

    @Override
    public List<AttendanceDTOs.AbsenceDTO> getChildModifiableAbsenceInfos(Long childId) {
        List<Absence> absences = absenceRepository.findUpcomingAbsences(childId);
        return childMapper.toAbsDto(absences);
    }

    @Override
    public AttendanceDTOs.AbsenceDTO findAbsenceByDate(Long childId, LocalDate startDate, LocalDate endDate) {
        Optional<Absence> absenceOp = absenceRepository.findModifiableAbsence(startDate, endDate, childId);
        if(absenceOp.isPresent()) {
            Absence absence = absenceOp.get();
            return childMapper.toAbsDto(absence);
        }
        return null;
    }

    @Override
    public AttendanceDTOs.ChildDTO registerChild(String name) {
        Child child = childRepository.save(
                new Child(name, getCenter())
        );
        return childMapper.toChildDto(child);
    }

    @Override
    @Transactional
    public AttendanceDTOs.CommuteTimeDTO createOrChangeCheckInOutTime(Long childId, DayOfTheWeek dayOfTheWeek, LocalTime checkInTime, LocalTime checkOutTime) {
        Child child = findChildById(childId);

        CommuteTimes commuteTime = commuteTimesRepository.findByChild_IdAndDayOfTheWeek(childId, dayOfTheWeek)
                .orElseGet(() -> {
                    // 새로 생성할 때는 null로 초기화
                    CommuteTimes newCommuteTime = new CommuteTimes(dayOfTheWeek, null, null, child);
                    child.addCommuteTime(newCommuteTime);
                    return newCommuteTime;
                });

        // 시간 업데이트 (새로운 엔티티든 기존 엔티티든 동일하게 처리)
        if(checkInTime != null) commuteTime.setCheckInTime(checkInTime);
        if(checkOutTime != null) commuteTime.setCheckOutTime(checkOutTime);

        // DB에 저장
        commuteTimesRepository.save(commuteTime);

        // 전체 스케줄 조회
        // 아래 코드들은 deprecated
//        List<AttendanceDTOs.DayCommuteTimeDTO> list = commuteTimesRepository.findByChild_Id(childId).stream()
//                .map(ct -> new AttendanceDTOs.DayCommuteTimeDTO(
//                        ct.getDayOfTheWeek(),
//                        ct.getCheckInTime(),
//                        ct.getCheckOutTime()
//                ))
//                .toList();

//        AttendanceDTOs.ChildDTO childDTO = childMapper.toChildDto(child);
//        return new AttendanceDTOs.CommuteTimeDTO(childDTO, list);

        return childMapper.toCoMuDto(child);
    }

    @Override
    @Transactional
    public AttendanceDTOs.AbsenceDTO registerAbsence(Long childId, LocalDate startDate, LocalDate endDate, String memo) {
        // 날짜 유효성 검증 추가
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("시작일이 종료일보다 늦을 수 없습니다.");
        }
        Child child = findChildById(childId);
        Absence absence = new Absence(child, startDate, endDate, memo);
        absence = absenceRepository.save(absence);
        return childMapper.toAbsDto(absence);
    }

    @Override
    public void deleteChildById(Long childId) {
        Child child = findChildById(childId);
        childRepository.delete(child);
    }

    @Override
    public void deleteAbsenceById(Long absenceId) {
        Absence absence = absenceRepository.findById(absenceId).orElseThrow(
                () -> new ObjectNotFoundException(absenceId + "에 해당하는 Absence 객체가 없습니다.")
        );
        absenceRepository.delete(absence);
    }

    @Override
    public List<AttendanceDTOs.CommuteTimeDTO> findAllChildrenDetailByCenter() {
        Center center = getCenter();
        List<Child> children = childRepository.findAllChildWithCommuteTimes(center.getId());
        return childMapper.toCoMuDto(children);
    }

    public Child findChildById(Long childId){
        return childRepository.findById(childId).orElseThrow(() -> new ObjectNotFoundException("NOT FOUND"));
    }


    public Center getCenter(){
        // 선생 유저 가져옴
        return userService.getUsersCenter();
    }
}
