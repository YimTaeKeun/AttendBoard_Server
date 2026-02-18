package com.ytk.project.AttendBoard.domain.schedular.task;

import com.ytk.project.AttendBoard.domain.alerter.service.AlerterService;
import com.ytk.project.AttendBoard.domain.attendance.dto.AttendanceDTOs;
import com.ytk.project.AttendBoard.domain.attendance.entity.Child;
import com.ytk.project.AttendBoard.domain.attendance.entity.CommuteTimes;
import com.ytk.project.AttendBoard.domain.attendance.repository.ChildRepository;
import com.ytk.project.AttendBoard.domain.attendance.repository.CommuteTimesRepository;
import com.ytk.project.AttendBoard.domain.attendance.service.AbsService;
import com.ytk.project.AttendBoard.domain.attendance.util.AttendanceUtil;
import com.ytk.project.AttendBoard.domain.center.entity.Center;
import com.ytk.project.AttendBoard.domain.schedular.util.DynamicTaskManager;
import com.ytk.project.AttendBoard.domain.schedular.util.ScheduleTaskHelper;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import com.ytk.project.AttendBoard.domain.usr.repository.UserRepository;
import com.ytk.project.AttendBoard.global.exception.InternalServerException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * 아이들 등하원과 관련한 Task를 등록합니다.
 * */
@Slf4j
@Component
@RequiredArgsConstructor
public class AttendTask{
    private final String startTaskPrefix = "ATStart";
    private final String endTaskPrefix = "ATEnd";
    private final Long minusMinutes = 3L;

    private final DynamicTaskManager dynamicTaskManager;
    private final ChildRepository childRepo;
    private final AbsService absService;
    private final UserRepository userRepo;
    private final AlerterService alerterService;

    public void uploadTask(){
        // 등원 알림 등록
        List<AttendanceDTOs.CheckInOutDTO> result = absService.findAllTodayAttendChildren();
        log.debug("알림 등록 시작");
        result.forEach(
                checkInOutDTO -> {
                    log.debug("{} 등록 중...", checkInOutDTO.child().name());
                    Child child = childRepo.findById(checkInOutDTO.child().id())
                            .orElseThrow(() -> new InternalServerException("예상치 못한 오류"));
                    if(checkInOutDTO.checkInTime() == null || checkInOutDTO.checkOutTime() == null) return;
                    Center center = child.getCenter();
                    List<User> users = userRepo.findAllByCenter_Id(center.getId());
                    LocalDateTime onTime = ScheduleTaskHelper.generateBeforeLocalDateTime(
                            checkInOutDTO.checkInTime(),
                            minusMinutes
                    );
                    String taskId = ScheduleTaskHelper.generateTaskId(
                            startTaskPrefix,
                            onTime,
                            child.getId()
                    );

                    dynamicTaskManager.uploadSchedule(
                            () -> alerterService.alert(
                                    users,
                                    "등원 알림",
                                    String.format("%s 학생 등원 %d분 전 입니다.", child.getChildName(), minusMinutes)
                            ),
                            taskId,
                            onTime
                    );

                }
        );

        // 하원 알림 등록
    }

}
