package com.ytk.project.AttendBoard.domain.alerter.repository;

import com.ytk.project.AttendBoard.domain.alerter.entity.FCMToken;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FCMTokenRepository extends JpaRepository<FCMToken, Long> {
    Optional<FCMToken> findByUserAndDeviceType(User user, String deviceType);
    List<FCMToken> findByUser(User user);
}
