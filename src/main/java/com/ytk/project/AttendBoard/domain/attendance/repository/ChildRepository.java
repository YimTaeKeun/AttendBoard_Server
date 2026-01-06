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
}
