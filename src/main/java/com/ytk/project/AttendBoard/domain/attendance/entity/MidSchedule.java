package com.ytk.project.AttendBoard.domain.attendance.entity;

import com.ytk.project.AttendBoard.domain.usr.entity.User;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class MidSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 한 아이는 반드시 하나의 재등원 스케줄만 가질 수 있습니다.
     * */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "child_id", unique = true) // 1대 1이기 때문에 반드시 unique 제약 조건을 걸어줍니다.
    private Child child;

    @Enumerated(EnumType.STRING)
    DayOfTheWeek dayOfTheWeek; // 요일 정보

    // 고정 스케줄 시작 시간
    @Column
    private LocalTime fixedScheduleStartTime;

    // 센터 재등원 시간
    @Column
    private LocalTime fixedScheduleEndTime;

    public MidSchedule(
            Child child,
            DayOfTheWeek dayOfTheWeek,
            LocalTime fixedScheduleStartTime,
            LocalTime fixedScheduleEndTime
    ) {
        this.child = child;
        this.dayOfTheWeek = dayOfTheWeek;
        this.fixedScheduleStartTime = fixedScheduleStartTime;
        this.fixedScheduleEndTime = fixedScheduleEndTime;
    }
}
