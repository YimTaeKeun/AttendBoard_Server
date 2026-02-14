package com.ytk.project.AttendBoard.domain.attendance.repository;

import com.ytk.project.AttendBoard.domain.attendance.entity.Absence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AbsenceRepository extends JpaRepository<Absence,Long> {
    /**
     * 특정 날짜 기준으로 특정 센터 결석생들 조회
     * 아이들의 객체 반환
     * */
    @Query("SELECT DISTINCT a FROM Absence a " +
            "JOIN FETCH a.child c " + // 다대 일 조인
            "JOIN FETCH c.center cen " + // 다대 일 조인
            "WHERE a.startDate <= :date " +
            "AND a.endDate >= :date " +
            "AND cen.id = :centerId")
    List<Absence> findTodayAbsentChildrenByCenterId(Long centerId, LocalDate date);

    /**
     * 오늘 날짜 기준으로 특정 센터 결석생 조회
     * 결석하는 아이의 객체 반환
     * */
    @Query("SELECT DISTINCT a FROM Absence a " +
            "WHERE a.endDate >= CURRENT_DATE " +
            "AND current_date >= a.startDate " +
            "AND a.child.center.id = :centerId " +
            "AND a.child.id = :childId")
    List<Absence> findTodayAbsence(Long centerId, Long childId);

    /**
     * startDate와 endDate 사이에 기준 날짜가 있는 객체를 가져옵니다.
     * */
    @Query("SELECT a FROM Absence a " +
            "WHERE a.startDate <= :targetDate " +
            "AND :targetDate <= a.endDate " +
            "AND a.child.id = :childId")
    Optional<Absence> findModifiableObject(LocalDate targetDate, Long childId);

    /**
     * 특정 아이의 다가오는 결석 객체들을 가져옵니댜. 즉, 수정 가능한 결석 객체들을 가져옵니다.
     * */
    @Query("SELECT a FROM Absence a " +
            "JOIN FETCH a.child c " +
            "WHERE a.endDate >= CURRENT_DATE " +
            "AND c.id = :childId")
    List<Absence> findUpcomingAbsences(Long childId);


    /**
     * startDate 혹은 endDate와 겹치는 결석 객체를 가져옵니다.
     * */
    @Query("SELECT a from Absence AS a " +
            "WHERE ((a.endDate >= :sDate " +
            "AND a.startDate <= :sDate) " +
            "OR (a.endDate >= :eDate " +
            "AND a.startDate <= :eDate)) " +
            "AND a.child.id = :childId")
    Optional<Absence> findModifiableAbsence(LocalDate sDate, LocalDate eDate, Long childId);
}
