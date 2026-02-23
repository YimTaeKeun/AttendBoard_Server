package com.ytk.project.AttendBoard.global.entity;

import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@EntityListeners(AuditingEntityListener.class)
@MappedSuperclass
@Getter
public class BaseEntity {
    @CreatedDate
    @ColumnDefault("'2025-01-01 00:00:00'")
    private LocalDateTime createdDate;

    @LastModifiedDate
    @ColumnDefault("'2025-01-01 00:00:00'")
    private LocalDateTime lastModifiedDate;

    @ColumnDefault("false")
    private Boolean isDeleted;
}
