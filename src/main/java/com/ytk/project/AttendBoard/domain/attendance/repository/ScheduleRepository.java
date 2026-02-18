package com.ytk.project.AttendBoard.domain.attendance.repository;

import com.ytk.project.AttendBoard.domain.attendance.entity.DayOfTheWeek;
import com.ytk.project.AttendBoard.domain.attendance.entity.MidSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ScheduleRepository extends JpaRepository<MidSchedule, Long> {
     List<MidSchedule> findByChild_Id(Long childId);

    /**
     * 시작 시간이나 재등원 시간이 겹치는 인스턴스가 있는지 탐색합니다.
     * */
    @Query("SELECT m FROM MidSchedule AS m " +
            "JOIN FETCH m.child c " +
            "WHERE c.id = :childId " +
            "AND m.dayOfTheWeek = :dayOfTheWeek " +
            "AND ((m.fixedScheduleStartTime <= :sTime " +
            "AND :sTime <= m.fixedScheduleEndTime) " +
            "OR (m.fixedScheduleStartTime <= :eTime " +
            "AND :eTime <= m.fixedScheduleEndTime))")
    Optional<MidSchedule> findOverlapInstance(Long childId, DayOfTheWeek dayOfTheWeek, LocalTime sTime, LocalTime eTime);

    /**
     * 페치 조인을 통하여 유저와 아이들을 모두 동시에 조회합니다.
     * */
    @Query("SELECT m FROM MidSchedule AS m " +
            "JOIN FETCH m.child c " + // 다대일
            "JOIN FETCH c.center cen " + // 다대일
            "JOIN FETCH cen.admins " +
            "WHERE m.dayOfTheWeek = :dayOftheWeek") // 1대 다
    List<MidSchedule> findByDayWithChildAndCenterAndAdmins(DayOfTheWeek dayOftheWeek);
}
