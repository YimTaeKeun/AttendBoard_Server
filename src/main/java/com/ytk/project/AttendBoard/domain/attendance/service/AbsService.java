package com.ytk.project.AttendBoard.domain.attendance.service;

import com.ytk.project.AttendBoard.domain.attendance.dto.AttendanceDTOs;
import com.ytk.project.AttendBoard.domain.attendance.entity.DayOfTheWeek;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AbsService {
    /*
     * <h2> 반드시 Absence 객체 까지만 구현하고 바로 AI 테스팅 들어갈 것</h2>
     *
     * */
    /*
    ## 조회 메서드
    * */

    /**
     * 이름을 바탕으로 아이들을 검색합니다. 리스트의 길이가 1이라면, 해당 아이 객체를 획득합니다.
     * */
    List<AttendanceDTOs.ChildDTO> searchChildrenByName(String name);

    /**
     * 아이 id를 바탕으로 Child 엔티티를 찾아냅니다.
     * */
    AttendanceDTOs.ChildDTO findById(Long id);

    /**
     * 특정 아이의 등하원 스케줄을 조회합니다.
     * */
    AttendanceDTOs.CommuteTimeDTO searchCommuteTimes(Long childId);

    /**
     * 현재 센터의 모든 아이들을 가져옵니다.
     * */
    List<AttendanceDTOs.ChildDTO> searchChildrenByCenter();


    /**
     * 오늘 자 센터의 모든 결석생들을 가져옵니다.
     * */
    List<AttendanceDTOs.AbsenceDTO> findAllTodayAbsentChildren();

    /**
     * 오늘 자 센터의 모든 센터 등원생들을 가져옵니다.
     * */
    List<AttendanceDTOs.CheckInOutDTO> findAllTodayAttendChildren();

    /**
     * 특정 아이의 수정가능한 결석 정보를 모두 가져옵니다.
     * @param childId 결석생의 id를 의미합니다.
     * */
    List<AttendanceDTOs.AbsenceDTO> getChildModifiableAbsenceInfos(Long childId);

    /**
     * 특정 날짜에 해당 아이의 결석 객체가 있는지 판단합니다.
     * */
    AttendanceDTOs.AbsenceDTO findAbsenceByDate(Long childId, LocalDate startDate, LocalDate endDate);

    /**
     * 아이들 상세 정보를 가져옵니다. AI 채팅에 사용되지 않습니다.
     * */
    List<AttendanceDTOs.CommuteTimeDTO> findAllChildrenDetailByCenter();

    /**
     * 특정 아이에 상세 정보를 가져옵니다.
     * */
    AttendanceDTOs.ChildDetailDTO getChildDetail(Long childId);


    /*
    ## 등록/수정 메서드
    * */

    /**
     * 아이 이름을 바탕으로 엔티티 인스턴스를 등록합니다.
     * 센터는 선생님이 속한 센터를 바탕으로 등록합니다.
     * */
    AttendanceDTOs.ChildDTO registerChild(String name);

    /**
     * childId를 바탕으로 해당 아이 객체의 고정 등하원 시간을 등록/변경합니다.
     * checkInTime과 checkOutTime 둘 중 하나 null이 될 수 있으며, 둘 중 하나 혹은 모두 저장이 되는 방식입니다.
     * */
    AttendanceDTOs.CommuteTimeDTO createOrChangeCheckInOutTime(Long childId, DayOfTheWeek dayOfTheWeek, LocalTime checkInTime, LocalTime checkOutTime);



    /**
     * 특정 아이의 결석 객체를 등록합니다.
     * startDate와 endDate는 null이 될 수 없습니다.
     * */
    AttendanceDTOs.AbsenceDTO registerAbsence(Long childId, LocalDate startDate, LocalDate endDate, String memo);





    /*
    삭제 메서드
    * */

    /**
     * 아이 객체를 삭제합니다.
     * */
    void deleteChildById(Long childId);

    /**
     * 결석 객체를 삭제합니다.
     * */
    void deleteAbsenceById(Long absenceId);
}
