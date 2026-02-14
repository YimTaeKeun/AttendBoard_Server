package com.ytk.project.AttendBoard.domain.alerter.repository;

import com.ytk.project.AttendBoard.domain.alerter.entity.FCMToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FCMTokenRepository extends JpaRepository<FCMToken, Long> {
}
