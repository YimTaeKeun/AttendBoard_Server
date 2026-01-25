package com.ytk.project.AttendBoard.domain.attendance.service;

import com.ytk.project.AttendBoard.domain.attendance.dto.AttendanceDTOs;
import com.ytk.project.AttendBoard.domain.attendance.dto.ChildMapper;
import com.ytk.project.AttendBoard.domain.attendance.entity.*;
import com.ytk.project.AttendBoard.domain.attendance.repository.*;
import com.ytk.project.AttendBoard.domain.attendance.util.AttendanceUtil;
import com.ytk.project.AttendBoard.domain.center.entity.Center;
import com.ytk.project.AttendBoard.domain.usr.util.UserUtil;
import com.ytk.project.AttendBoard.global.authentication.CustomUserDetails;
import com.ytk.project.AttendBoard.global.exception.Forbidden;
import com.ytk.project.AttendBoard.global.exception.ObjectNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AbsServiceImpl implements AbsService {

    // 유틸 클래스
    private final AttendanceUtil util;
    // Child 매퍼 클래스
    private final ChildMapper childMapper;
    // 유저 유틸 (로그인 된 선생과 연관된 센터 특정 위해)
    private final UserUtil userUtil;

    // 결석 리포지토리
    private final AbsenceRepository absenceRepository;

    // 등하원 시간표 리포지토리
    private final CommuteTimesRepository commuteTimesRepository;

    // 아이들 리포지토리 (& 고정 스케줄)
    private final ChildRepository childRepository;

    // 변동 스케줄 레포
    private final TodayCheckInOutRepository tCIORepository;

    // 중간 스케줄 레포
    private final ScheduleRepository midScheduleRepository;

    @Override
    public List<AttendanceDTOs.ChildDTO> searchChildrenByName(String name) {
        Center center = userUtil.getAffiliatedCenter();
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
        Center center = userUtil.getAffiliatedCenter();
        List<Child> children =  childRepository.findAllByCenter_Id(
                center.getId()
        );
        return childMapper.toChildDto(children);
    }

    @Override
    public List<AttendanceDTOs.AbsenceDTO> findAllTodayAbsentChildren() {
        List<Absence> absences = absenceRepository.findTodayAbsentChildrenByCenterId(userUtil.getAffiliatedCenter().getId(), LocalDate.now());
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
                new Child(name, userUtil.getAffiliatedCenter())
        );
        return childMapper.toChildDto(child);
    }

    @Override
    @Transactional
    public AttendanceDTOs.CommuteTimeDTO createOrChangeCheckInOutTime(Long childId, DayOfTheWeek dayOfTheWeek, LocalTime checkInTime, LocalTime checkOutTime) {
        // 선생님 권한만 접근 허용
        userUtil.validateTeacher();

        Child child = findChildById(childId);

        // 소석 센터의 아이가 맞는지 검증
        util.validateAffiliatedCenterWithChild(child);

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
        Center center = userUtil.getAffiliatedCenter();
        List<Child> children = childRepository.findAllChildWithCommuteTimes(center.getId());
        return childMapper.toCoMuDto(children);
    }

    public Child findChildById(Long childId){
        return childRepository.findById(childId).orElseThrow(() -> new ObjectNotFoundException("NOT FOUND"));
    }

    @Override
    @Transactional
    public List<AttendanceDTOs.CheckInOutDTO> findAllTodayAttendChildren() {
        DayOfTheWeek todayDayOfWeek = util.getDayOfTheWeek(LocalDate.now()); // 평일이 아니면 빠르게 예외를 처리하기 위해 요일 정보를 먼저 가져옵니다.

        Center center = userUtil.getAffiliatedCenter();
        // 모든 아이들을 조회합니다.
        List<Child> allChildren = childRepository.findAllChildWithCommuteTimes(center.getId());
        // 오늘의 결석생들을 조회한 후 제거합니다.
        List<Absence> absences = absenceRepository.findTodayAbsentChildrenByCenterId(center.getId(), LocalDate.now());
        Set<Long> childIds = absences
                .stream()
                .map(abs -> abs.getChild().getId())
                .collect(Collectors.toSet()); // 결석 객체 중복 때문에

        List<Child> children = allChildren.stream().filter(
                child -> !childIds.contains(child.getId())
        ).toList();

        // 오늘자 변동 스케줄
        List<TodayCheckInOut> tCios = tCIORepository.findTodayFluentSchedule(center.getId(), LocalDate.now());
        // Child ID를 키로 하는 Map 생성 (CHECKIN, CHECKOUT을 구분해서 저장)
        Map<Long, TodayCheckInOut> checkInMap = new HashMap<>();
        Map<Long, TodayCheckInOut> checkOutMap = new HashMap<>();

        for (TodayCheckInOut schedule : tCios) {
            Long childId = schedule.getChild().getId();
            if (schedule.getCheckInOutType() == CheckInOutType.CHECKIN) {
                checkInMap.put(childId, schedule);
            } else if (schedule.getCheckInOutType() == CheckInOutType.CHECKOUT) {
                checkOutMap.put(childId, schedule);
            }
        }

        List<AttendanceDTOs.CheckInOutDTO> checkInOutDTOs = new ArrayList<>();


        for(Child child: children){
            LocalTime checkInTime = null;
            LocalTime checkOutTime = null;

            // 임시 스케줄이 있으면 임시 스케줄 사용
            if (checkInMap.containsKey(child.getId())) checkInTime = checkInMap.get(child.getId()).getCheckTime();
            if (checkOutMap.containsKey(child.getId())) checkOutTime = checkOutMap.get(child.getId()).getCheckTime();


            // 임시 스케줄이 없으면 고정 스케줄에서 오늘 요일에 해당하는 시간 사용
            if (checkInTime == null || checkOutTime == null) {
                for (CommuteTimes commuteTime : child.getCommuteTimes()) {
                    if (commuteTime.getDayOfTheWeek() == todayDayOfWeek) {
                        if (checkInTime == null) checkInTime = commuteTime.getCheckInTime();
                        if (checkOutTime == null) checkOutTime = commuteTime.getCheckOutTime();
                        break;
                    }
                }
            }

            AttendanceDTOs.CheckInOutDTO dto = new AttendanceDTOs.CheckInOutDTO(
                    childMapper.toChildDto(child),
                    checkInTime,
                    checkOutTime
            );
            checkInOutDTOs.add(dto);
        }
        return checkInOutDTOs;
    }

    @Override
    public AttendanceDTOs.ChildDetailDTO getChildDetail(Long childId) {
        // 선생님 역할만 조회 가능
        userUtil.validateTeacher();
        Child child = childRepository.findChildWithAll(childId).orElseThrow(() -> new ObjectNotFoundException("NOT FOUND"));
        util.validateAffiliatedCenterWithChild(child);
        MidSchedule schedule = midScheduleRepository.findByChild_Id(childId).orElse(null);
        List<Absence> absences = absenceRepository.findUpcomingAbsences(child.getId());
        return childMapper.toChildDetailDto(child, absences, schedule);
    }
}
