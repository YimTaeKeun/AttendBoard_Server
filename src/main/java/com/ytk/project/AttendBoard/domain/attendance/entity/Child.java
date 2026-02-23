package com.ytk.project.AttendBoard.domain.attendance.entity;

import com.ytk.project.AttendBoard.domain.center.entity.Center;
import com.ytk.project.AttendBoard.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@SQLDelete(sql = "UPDATE child SET is_deleted = true WHERE id = ?")
@SQLRestriction("is_deleted = false")
public class Child extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "center_id")
    private Center center;

    @Column(nullable = false)
    private String childName;

    // 재등원 시간
    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MidSchedule> midSchedules = new ArrayList<>();

    // 고정 등원 시간
    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CommuteTimes> commuteTimes = new ArrayList<>();

    @OneToMany(mappedBy = "child",  cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Absence> absences = new ArrayList<>();

    public Child(String childName, Center center) {
        this.center = center;
        this.childName = childName;
    }

    public void addCommuteTime(CommuteTimes newCommuteTime) {
        this.commuteTimes.add(newCommuteTime);
        if(newCommuteTime.getChild() != this) {
            newCommuteTime.setChild(this);
        }
    }
}
