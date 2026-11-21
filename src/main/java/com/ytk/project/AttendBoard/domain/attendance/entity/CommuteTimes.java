package com.ytk.project.AttendBoard.domain.attendance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

@Entity
@Getter @Setter
@NoArgsConstructor
public class CommuteTimes {
    @Id
    @GeneratedValue
    private Long id;

    @Enumerated(value = EnumType.STRING)
    private DayOfTheWeek dayOfTheWeek; // 요일

    // 등원 시간
    private LocalTime checkInTime;

    // 하원 시간
    private LocalTime checkOutTime;

    // 관련 아이
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "child_id")
    private Child child;

    public CommuteTimes(DayOfTheWeek dayOfTheWeek,  LocalTime checkInTime, LocalTime checkOutTime, Child child) {
        this.dayOfTheWeek = dayOfTheWeek;
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
        this.child = child;
    }
}
