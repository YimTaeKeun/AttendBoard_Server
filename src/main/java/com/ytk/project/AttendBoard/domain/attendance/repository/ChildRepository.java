package com.ytk.project.AttendBoard.domain.attendance.repository;

import com.ytk.project.AttendBoard.domain.attendance.entity.Child;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChildRepository extends JpaRepository<Child,Long> {
    List<Child> findAllByCenter_IdAndChildNameContaining(Long centerId, String childName);

    /**
     * 특정 센터 내 모든 아이들을 가져옵니다.
     * */
    List<Child> findAllByCenter_Id(Long centerId);

    /**
     * 센터 등원 시간표와 함께 조회됩니다.
     * */
    @Query("SELECT c FROM Child c " +
            "JOIN FETCH c.commuteTimes " + // 일대 다 조인
            "JOIN FETCH c.center " + // 다대 일 조인
            "WHERE c.center.id = :centerId")
    List<Child> findAllChildWithCommuteTimes(Long centerId);
}
