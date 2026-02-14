package com.ytk.project.AttendBoard.domain.alerter.entity;

import com.ytk.project.AttendBoard.domain.usr.entity.User;
import com.ytk.project.AttendBoard.global.entity.BaseEntity;
import jakarta.persistence.*;

@Entity
public class FCMToken extends BaseEntity {
    @Id
    @GeneratedValue
    private Long id;

    private String token;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}
