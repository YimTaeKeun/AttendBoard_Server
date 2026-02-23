package com.ytk.project.AttendBoard.domain.center.entity;

import com.ytk.project.AttendBoard.domain.attendance.entity.Child;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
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
@SQLDelete(sql = "UPDATE center SET is_deleted = true WHERE id = ?")
@SQLRestriction("is_deleted = false")
public class Center extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String centerName;

    @Column(unique = true, length = 500, nullable = false)
    private String centerAddress;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "center")
    private List<Child> children = new ArrayList<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "center") // 센터가 없어지면 유저가 없어지는건 리스크가 크므로 cascade 전략 채택하지 않습니다.
    private List<User> admins = new ArrayList<>();

    public Center(String centerName, String centerAddress) {
        this.centerName = centerName;
        this.centerAddress = centerAddress;
    }
}
