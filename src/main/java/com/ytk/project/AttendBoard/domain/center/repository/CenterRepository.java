package com.ytk.project.AttendBoard.domain.center.repository;

import com.ytk.project.AttendBoard.domain.center.entity.Center;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CenterRepository extends JpaRepository<Center, Long> {
}
