package com.ytk.project.AttendBoard.domain.attendance.repository;

import com.ytk.project.AttendBoard.domain.attendance.entity.Absence;
import com.ytk.project.AttendBoard.domain.attendance.entity.Child;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AbsenceRepository extends JpaRepository<Absence,Long> {
    /**
     * 오늘 날짜 기준으로 특정 센터 결석생들 조회
     * 아이들의 객체 반환
     * */
    @Query("SELECT DISTINCT a.child FROM Absence a " +
            "WHERE a.startDate <= CURRENT_DATE " +
            "AND a.endDate >= CURRENT_DATE " +
            "AND a.child.center.id = :centerId")
    List<Child> findTodayAbsentChildrenByCenterId(Long centerId);
}
