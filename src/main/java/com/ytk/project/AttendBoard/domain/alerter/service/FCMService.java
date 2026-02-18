package com.ytk.project.AttendBoard.domain.alerter.service;

import com.ytk.project.AttendBoard.domain.alerter.entity.FCMToken;
import com.ytk.project.AttendBoard.domain.alerter.repository.FCMTokenRepository;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import com.ytk.project.AttendBoard.domain.usr.util.UserUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FCMService {

    private final FCMTokenRepository fcmTokenRepository;
    private final UserUtil userUtil;

    @Transactional
    public void registerOrChangeFCMToken(String token, String deviceType){
        // 로그인 된 유저를 가져옵니다.
        User authenticatedUser = userUtil.getAuthenticatedUser(User.class);
        FCMToken fcmToken = fcmTokenRepository.findByUserAndDeviceType(authenticatedUser, deviceType).orElse(
                new FCMToken(token, deviceType, authenticatedUser)
        );
        fcmToken.setToken(token);
        fcmTokenRepository.save(fcmToken);
    }
}
