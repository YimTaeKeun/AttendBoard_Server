package com.ytk.project.AttendBoard.domain.attendance.repository;

import com.ytk.project.AttendBoard.domain.attendance.entity.Child;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChildRepository extends JpaRepository<Child,Long> {
    List<Child> findAllByCenterIdAndChildNameContaining(Long centerId, String childName);
}
