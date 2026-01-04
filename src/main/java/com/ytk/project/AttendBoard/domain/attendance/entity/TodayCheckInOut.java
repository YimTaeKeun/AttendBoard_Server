package com.ytk.project.AttendBoard.domain.attendance.entity;

import com.ytk.project.AttendBoard.domain.usr.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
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

    public TodayCheckInOut(Child child){
        this.child = child;
    }

    public TodayCheckInOut(Child child, CheckInOutType checkInOutType, LocalDate checkDate, LocalTime checkTime) {
        this.child = child;
        this.checkInOutType = checkInOutType;
        this.checkDate = checkDate;
        this.checkTime = checkTime;
    }
}
