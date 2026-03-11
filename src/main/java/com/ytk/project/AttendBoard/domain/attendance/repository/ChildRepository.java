package com.ytk.project.AttendBoard.domain.attendance.repository;

import com.ytk.project.AttendBoard.domain.attendance.entity.Child;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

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
    @Query("SELECT DISTINCT c FROM Child c " +
            "JOIN FETCH c.center cen " + // 다대 일 조인
            "LEFT JOIN FETCH c.commuteTimes " + // 일대 다 조인, 시간표 비어있는 친구들도 조회하기 위해 LEFT JOIN
            "WHERE cen.id = :centerId " +
            "ORDER BY c.childName"
    )
    List<Child> findAllChildWithCommuteTimes(Long centerId);

    /**
     * 아이와 관련된 모든 것을 페치 조인으로 감당합니다.
     * */
    @Query("SELECT c FROM Child c " +
            "LEFT JOIN FETCH c.commuteTimes ct " + // 일대 다 페치 조인, childId에 해당하는 아이만 commuteTimes 갖고옴
            "JOIN FETCH c.center cen " + // 다대 일 페치 조인
            "WHERE c.id = :childId " +
            "ORDER BY c.childName")
    Optional<Child> findChildWithAll(Long childId);
}
