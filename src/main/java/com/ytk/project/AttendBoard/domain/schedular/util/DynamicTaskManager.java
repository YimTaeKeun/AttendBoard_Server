package com.ytk.project.AttendBoard.domain.schedular.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

/**
 * 태스크를 등록, 삭제 등 동적 스케줄들을 관리하는 역할을 합니다.
 * */
@Slf4j
@Component
@RequiredArgsConstructor
public class DynamicTaskManager {
    private final TaskScheduler taskScheduler;
    // 스케줄 ID -> ScheduledFuture 매핑
    private final Map<String, ScheduledFuture<?>> scheduledTasks = new ConcurrentHashMap<>();


    /**
     * 스케줄 등록
     * */
    public void uploadSchedule(Runnable task, String scheduleId, LocalDateTime scheduleTime){
        Instant scheduleTimeInstant = scheduleTime.atZone(ZoneId.of("Asia/Seoul")).toInstant();
        uploadSchedule(task, scheduleId, scheduleTimeInstant);
    }

    public void uploadSchedule(Runnable task, String scheduleId, Instant scheduleTime){
        ScheduledFuture<?> futureTask = taskScheduler.schedule(task, scheduleTime);
        scheduledTasks.put(scheduleId, futureTask);
        log.info("scheduleId: {} 등록 완료.", scheduleId);
    }

    public void uploadSchedule(Runnable task, String scheduleId, CronTrigger trigger){
        ScheduledFuture<?> futureTask = taskScheduler.schedule(task, trigger);
        scheduledTasks.put(scheduleId, futureTask);
        log.info("scheduleId: {} 등록 완료.", scheduleId);
    }


    /**
     * 스케줄 취소
     */
    public void cancelSchedule(String scheduleId) {
        ScheduledFuture<?> future = scheduledTasks.remove(scheduleId);
        if (future != null && !future.isDone()) {
            future.cancel(false);
            log.info("id: {} 취소.", scheduleId);
        }
    }
}
