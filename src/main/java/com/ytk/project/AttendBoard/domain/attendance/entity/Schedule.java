package com.ytk.project.AttendBoard.domain.attendance.entity;

import com.ytk.project.AttendBoard.domain.usr.entity.User;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Getter
public class Schedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "child_id")
    private Child child;

    // 고정 스케줄 시작 시간
    @Column
    private LocalTime fixedScheduleStartTime;

    // 센터 재등원 시간
    @Column
    private LocalTime fixedScheduleEndTime;
}
