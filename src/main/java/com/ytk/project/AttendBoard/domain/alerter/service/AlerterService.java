package com.ytk.project.AttendBoard.domain.alerter.service;

import com.google.firebase.messaging.AndroidConfig;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import com.ytk.project.AttendBoard.domain.alerter.entity.FCMToken;
import com.ytk.project.AttendBoard.domain.alerter.repository.FCMTokenRepository;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import com.ytk.project.AttendBoard.domain.usr.repository.UserRepository;
import com.ytk.project.AttendBoard.domain.usr.util.UserUtil;
import com.ytk.project.AttendBoard.global.exception.InternalServerException;
import com.ytk.project.AttendBoard.global.log.SkipAOPLog;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlerterService {
    private final UserRepository userRepo;
    private final UserUtil userUtil;
    private final FirebaseMessaging firebaseMessaging;
    private final FCMTokenRepository fcmTokenRepo;


    public void alert(String token, String title, String body){
        Message message = getMessageBuilder(token, title, body);
        try{
            firebaseMessaging.send(message);
            log.info("메시지 전송 완료.");
        } catch (Exception e){
            throw new InternalServerException("FCM 토큰 전송 실패: " + e.getMessage());
        }
    }

    @SkipAOPLog
    public void alert(User user, String title, String body){
        log.debug("user: {} 알림 발송", user.getUsername());
        List<FCMToken> userTokens = fcmTokenRepo.findByUser(user);
        if(userTokens.isEmpty()) return;
        userTokens.forEach(fcmToken -> alert(fcmToken.getToken(), title, body));
    }

    @SkipAOPLog
    public void alert(List<User> users, String title, String body){
        users.forEach(user -> alert(user, title, body));
    }


    public void alertToAll(String title, String body){
        userUtil.validateAdmin(); // 관리자인지 확인
        List<User> users = userRepo.findAll();
        alert(users, title, body);
    }

    private Message getMessageBuilder(String token, String title, String body){
        return Message.builder()
                .setToken(token)
                .setNotification(Notification.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build())
                .setAndroidConfig(AndroidConfig.builder()
                        .setPriority(AndroidConfig.Priority.HIGH)
                        .build())
                .build();
    }


}
