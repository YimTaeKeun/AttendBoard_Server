package com.ytk.project.AttendBoard.domain.attendance.entity;

import com.ytk.project.AttendBoard.domain.usr.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Absence {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "child_id")
    private Child child;

    // 결석 시작 날짜를 의미합니다.
    @Column
    private LocalDate startDate;

    // 결석 마지막 날짜를 의미합니다.
    @Column
    private LocalDate endDate;

    // 결석 사유 등록
    @Lob
    private String reason;

    public Absence(Child child, LocalDate startDate, LocalDate endDate, String reason) {
        this.child = child;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
    }
}
