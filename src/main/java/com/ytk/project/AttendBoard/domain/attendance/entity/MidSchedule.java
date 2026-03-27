package com.ytk.project.AttendBoard.domain.attendance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
     * 한 아이는 여러 개의 재등원 스케줄만 가질 수 있습니다.
     * */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "child_id")
    private Child child;

    @Enumerated(EnumType.STRING)
    DayOfTheWeek dayOfTheWeek; // 요일 정보

    // 고정 스케줄 시작 시간
    @Column
    private LocalTime fixedScheduleStartTime;

    // 센터 재등원 시간
    @Column
    private LocalTime fixedScheduleEndTime;

    // 메모
    @Column
    private String memo;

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

    // 메모 관련된 생성자 추가
    public MidSchedule(
            Child child,
            DayOfTheWeek dayOfTheWeek,
            LocalTime fixedScheduleStartTime,
            LocalTime fixedScheduleEndTime,
            String memo
    ) {
        this.child = child;
        this.dayOfTheWeek = dayOfTheWeek;
        this.fixedScheduleStartTime = fixedScheduleStartTime;
        this.fixedScheduleEndTime = fixedScheduleEndTime;
        this.memo = memo;
    }
}
