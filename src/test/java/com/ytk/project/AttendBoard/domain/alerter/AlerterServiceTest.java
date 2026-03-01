package com.ytk.project.AttendBoard.domain.alerter;

import com.ytk.project.AttendBoard.domain.alerter.entity.FCMToken;
import com.ytk.project.AttendBoard.domain.alerter.repository.FCMTokenRepository;
import com.ytk.project.AttendBoard.domain.alerter.service.AlerterService;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import com.ytk.project.AttendBoard.domain.usr.entity.UserRole;
import com.ytk.project.AttendBoard.domain.usr.repository.UserRepository;
import com.ytk.project.AttendBoard.domain.usr.util.UserUtil;
import com.ytk.project.AttendBoard.global.config.FirebaseConfig;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {
        AlerterService.class,
        FirebaseConfig.class
})
public class AlerterServiceTest {
    @MockitoBean
    private FCMTokenRepository fcmTokenRepository;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private UserUtil userUtil;

    @Autowired
    AlerterService alerterService;

//    @Test
//    @DisplayName("알림을 테스트합니다.")
//    public void alertTest(){
//        String fcmToken = "f_GxRRJKRwe8sAYH8Rsu0I:APA91bH9rwk1JoWq1Zp1mttGDYy3O159U8m6JkdX8l0LrLkM7xACbHxLg1i7jSkhpn4b-D8yAgNXgGfMa_Rchc3otnRvSQFH_x59HjJYnsGfycWxUA4m1So";
//        alerterService.alert(
//                fcmToken,
//                "테스트",
//                "알림 테스트"
//        );
//    }
}
