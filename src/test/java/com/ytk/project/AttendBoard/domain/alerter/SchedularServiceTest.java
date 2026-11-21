package com.ytk.project.AttendBoard.domain.alerter;

import com.ytk.project.AttendBoard.domain.alerter.repository.FCMTokenRepository;
import com.ytk.project.AttendBoard.domain.alerter.service.AlerterService;
import com.ytk.project.AttendBoard.domain.attendance.entity.MidSchedule;
import com.ytk.project.AttendBoard.domain.attendance.repository.ScheduleRepository;
import com.ytk.project.AttendBoard.domain.attendance.util.AttendanceUtil;
import com.ytk.project.AttendBoard.domain.center.repository.CenterRepository;
import com.ytk.project.AttendBoard.domain.schedular.service.ScheduledService;
import com.ytk.project.AttendBoard.domain.schedular.task.MidScheduleTask;
import com.ytk.project.AttendBoard.domain.schedular.util.DynamicTaskManager;
import com.ytk.project.AttendBoard.domain.usr.repository.UserRepository;
import com.ytk.project.AttendBoard.domain.usr.util.UserUtil;
import com.ytk.project.AttendBoard.global.config.FirebaseConfig;
import com.ytk.project.AttendBoard.global.config.SchedularConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {
        MidScheduleTask.class,
        DynamicTaskManager.class,
        SchedularConfig.class,
        AlerterService.class,
        FirebaseConfig.class,
})
public class SchedularServiceTest {
    @MockitoBean
    private FCMTokenRepository fcmTokenRepo;

    @MockitoBean
    private AttendanceUtil attendanceUtil;

    @MockitoBean
    private UserUtil userUtil;

    @MockitoBean
    private UserRepository userRepo;

    @MockitoBean
    private ScheduleRepository scheduleRepo;

    // AttendanceUtil이 내부에서 다른 빈을 더 요구하면 그것도 @MockitoBean으로 추가하세요.

    @Autowired
    private MidScheduleTask midScheduleTask;

    @Test
    public void 스케줄_등록_테스트() {
        midScheduleTask.uploadMidSchedule();
    }
}
