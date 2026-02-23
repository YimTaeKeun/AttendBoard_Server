package com.ytk.project.AttendBoard.domain.usr.entity;

import com.ytk.project.AttendBoard.domain.alerter.entity.FCMToken;
import com.ytk.project.AttendBoard.domain.center.entity.Center;
import com.ytk.project.AttendBoard.domain.usr.util.AuthReturnType;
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
@SQLDelete(sql = "UPDATE user SET is_deleted = true WHERE id = ?")
@SQLRestriction("is_deleted = false")
public class User extends BaseEntity implements AuthReturnType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private UserRole role; // 역할

    @Column(nullable = false)
    private String username;

    @Column(unique = true)
    private String socialUniqueId; // 소셜 로그인 유니크 아이디

    @Column
    private String registerService; // 소셜 로그인 가입 서비스 이름

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "center_id")
    private Center center;

    // 알림 발송을 위한 FCMToken
    @OneToMany(mappedBy = "user")
    private List<FCMToken> fcmTokens = new ArrayList<>();


    public boolean isAdmin() {
        return role == UserRole.ADMIN || role == UserRole.ADMIN_TEACHER;
    }

    public boolean isTeacher() {
        return role == UserRole.TEACHER
                || role == UserRole.CENTER_DIRECTOR
                || role == UserRole.ADMIN_TEACHER;
    }

    public boolean isCenterDirector() {
        return role == UserRole.CENTER_DIRECTOR;
    }

    public User(
        UserRole role,
        String username,
        String socialUniqueId,
        String registerService
    ){
        this.role = role;
        this.username = username;
        this.socialUniqueId = socialUniqueId;
        this.registerService = registerService;
    }
}
