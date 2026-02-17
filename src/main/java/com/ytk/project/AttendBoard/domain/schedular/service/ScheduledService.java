package com.ytk.project.AttendBoard.domain.schedular.service;

import com.ytk.project.AttendBoard.domain.alerter.service.AlerterService;
import com.ytk.project.AttendBoard.domain.attendance.entity.Child;
import com.ytk.project.AttendBoard.domain.attendance.entity.MidSchedule;
import com.ytk.project.AttendBoard.domain.attendance.repository.ScheduleRepository;
import com.ytk.project.AttendBoard.domain.attendance.util.AttendanceUtil;
import com.ytk.project.AttendBoard.domain.center.entity.Center;
import com.ytk.project.AttendBoard.domain.center.repository.CenterRepository;
import com.ytk.project.AttendBoard.domain.schedular.task.MidScheduleTask;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Service;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduledService {

    private final MidScheduleTask midScheduleTask;


    /**
     * 매 자정마다
     * */
    @Scheduled(cron = "0 0 0 * * *")
    public void autoSchedule(){
        DayOfWeek dayOfWeek = LocalDateTime.now().getDayOfWeek();
        // 주말엔 업로드 차단
        if(dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) return;
        midScheduleTask.uploadMidSchedule();
    }
}
