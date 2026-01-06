package com.ytk.project.AttendBoard.domain.attendance.repository;

import com.ytk.project.AttendBoard.domain.attendance.entity.CheckInOutType;
import com.ytk.project.AttendBoard.domain.attendance.entity.Child;
import com.ytk.project.AttendBoard.domain.attendance.entity.TodayCheckInOut;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.swing.text.html.Option;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TodayCheckInOutRepository extends JpaRepository<TodayCheckInOut,Long> {
    /**
     * 특정 센터에서 오늘 변동 등하원 스케줄 가져오기
     * */
    @Query("SELECT t FROM TodayCheckInOut t " +
            "WHERE t.checkDate = CURRENT_DATE " +
            "AND t.child.center.id = :centerId")
    List<TodayCheckInOut> findTodayFluentSchedule(@Param("centerId") Long centerId);

    /**
     * 날짜에 해당하는 스케줄 가져오기, 센터 상관 X
     * */
    List<TodayCheckInOut> findAllByCheckDateIs(LocalDate checkDate);

    @Query("SELECT t FROM TodayCheckInOut t " +
            "WHERE t.checkDate = CURRENT_DATE " +
            "AND t.child.id = :childId " +
            "AND t.checkInOutType = :checkInOutType")
    Optional<TodayCheckInOut> findTodayFluentScheduleByChildId(@Param("childId") Long childId,
                                                               @Param("checkInOutType") CheckInOutType checkInOutType);

    List<TodayCheckInOut> findAllByCheckDateIsAndChild_Id(LocalDate checkDate, Long childId);

    TodayCheckInOut findByCheckDateAndChild_IdAndCheckInOutType(LocalDate checkDate, Long childId, CheckInOutType checkInOutType);
}
