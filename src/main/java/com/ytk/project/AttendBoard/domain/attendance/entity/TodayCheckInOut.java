package com.ytk.project.AttendBoard.domain.attendance.entity;

import com.ytk.project.AttendBoard.domain.usr.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Getter
@Setter
public class TodayCheckInOut {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private CheckInOutType checkInOutType;

    // 날짜
    @Column
    private LocalDate checkDate;

    // 오늘 등하원 시간
    @Column
    private LocalTime checkTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "child_id")
    private Child child;
}
