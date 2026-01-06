package com.ytk.project.AttendBoard.domain.center.entity;

import com.ytk.project.AttendBoard.domain.attendance.entity.Child;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Getter
@NoArgsConstructor
public class Center {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String centerName;

    @Column(unique = true, length = 500, nullable = false)
    private String centerAddress;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "center")
    private List<Child> children;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "center")
    private List<User> admins;

    public Center(String centerName, String centerAddress) {
        this.centerName = centerName;
        this.centerAddress = centerAddress;
    }
}
