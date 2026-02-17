package com.ytk.project.AttendBoard.domain.schedular.task;

import com.ytk.project.AttendBoard.domain.alerter.service.AlerterService;
import com.ytk.project.AttendBoard.domain.attendance.entity.Child;
import com.ytk.project.AttendBoard.domain.attendance.entity.MidSchedule;
import com.ytk.project.AttendBoard.domain.attendance.repository.ScheduleRepository;
import com.ytk.project.AttendBoard.domain.attendance.util.AttendanceUtil;
import com.ytk.project.AttendBoard.domain.center.entity.Center;
import com.ytk.project.AttendBoard.domain.schedular.util.DynamicTaskManager;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 중간 스케줄 관련한 테스크를 선언합니다.
 * */
@Component
@RequiredArgsConstructor
@Slf4j
public class MidScheduleTask {

    private final Long minusMinutes = 3L; // 몇 분 전 알림
    private final String startTaskPrefix = "MSStart";
    private final String endTaskPrefix = "MSEnd";

    private final DynamicTaskManager dynamicTaskManager;

    private final ScheduleRepository scheduleRepo;
    private final AlerterService alerterService;
    private final AttendanceUtil attendanceUtil;

    public void uploadMidSchedule(){
        LocalDate now = LocalDate.now();
        List<MidSchedule> allMidSchedules = scheduleRepo.findByDayWithChildAndCenterAndAdmins(attendanceUtil.getDayOfTheWeek(now));
        allMidSchedules.forEach(
                midSchedule -> {
                    LocalTime startTime = midSchedule.getFixedScheduleStartTime();
                    LocalTime endTime = midSchedule.getFixedScheduleEndTime();
                    uploadMidSchedule(true, startTime, midSchedule);
                    uploadMidSchedule(false, endTime, midSchedule);
                }
        );
        log.info("스케줄 등록 완료");
    }

    private void uploadMidSchedule(boolean isStart, LocalTime scheduleTime, MidSchedule midSchedule){
        LocalDateTime dateTime = generateMinusDateTime(scheduleTime);
        String taskId = generateTaskId(isStart, dateTime, midSchedule.getId());
        Child child = midSchedule.getChild();
        Center center = child.getCenter();
        List<User> users = center.getAdmins();
        Instant scheduleTimeInstant = dateTime.atZone(ZoneId.of("Asia/Seoul")).toInstant();
        dynamicTaskManager.cancelSchedule(taskId); // 중복 스케줄 등록 방지
        String message = (isStart) ? String.format("%s 학생 중간 하원 시간 3분전 입니다.", child.getChildName()) : String.format("%s 학생 중간 재등원 시간 3분전 입니다.", child.getChildName());
        dynamicTaskManager.uploadSchedule(
                () -> alerterService.alert(
                        users,
                        "중간 스케줄 알림",
                        message
                ),
                taskId,
                scheduleTimeInstant
        );
        log.info("task: {} 등록 완료.", taskId);
    }

    private String generateTaskId(boolean isStart, LocalDateTime dateTime, Long midScheduleId){
        return String.format(
                "%s_%s_%d",
                isStart ? startTaskPrefix : endTaskPrefix,
                dateTime.format(DateTimeFormatter.ISO_DATE_TIME),
                midScheduleId
        );
    }

    private LocalDateTime generateMinusDateTime(LocalTime localTime){
        return LocalDateTime.of(LocalDateTime.now().toLocalDate(), localTime).minusMinutes(minusMinutes);
    }

}
