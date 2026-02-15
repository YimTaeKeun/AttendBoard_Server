package com.ytk.project.AttendBoard.domain.alerter.entity;

import com.ytk.project.AttendBoard.domain.usr.entity.User;
import com.ytk.project.AttendBoard.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@NoArgsConstructor
public class FCMToken extends BaseEntity {
    @Id
    @GeneratedValue
    private Long id;

    @Setter
    @Column(nullable = false, unique = true)
    private String token;

    @Column(nullable = false)
    private String deviceType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    public FCMToken(String token, String deviceType, User user) {
        this.token = token;
        this.deviceType = deviceType;
        this.user = user;
    }
}
