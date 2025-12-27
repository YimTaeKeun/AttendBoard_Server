package com.ytk.project.AttendBoard.domain.attendance.repository;

import com.ytk.project.AttendBoard.domain.attendance.entity.TodayCheckInOut;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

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
}
