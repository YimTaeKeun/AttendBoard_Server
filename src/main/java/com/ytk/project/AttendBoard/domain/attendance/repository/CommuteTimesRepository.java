package com.ytk.project.AttendBoard.domain.attendance.repository;

import com.ytk.project.AttendBoard.domain.attendance.entity.CommuteTimes;
import com.ytk.project.AttendBoard.domain.attendance.entity.DayOfTheWeek;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CommuteTimesRepository extends JpaRepository<CommuteTimes, Long> {
    List<CommuteTimes> findByChild_Id(Long childId);
    Optional<CommuteTimes> findByChild_IdAndDayOfTheWeek(Long childId, DayOfTheWeek dayOfTheWeek);
}
