package com.ytk.project.AttendBoard.domain.schedular.service;

import com.ytk.project.AttendBoard.domain.schedular.task.AttendTask;
import com.ytk.project.AttendBoard.domain.schedular.task.MidScheduleTask;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
public class ScheduleServiceTest {
    private final MidScheduleTask midScheduleTask;
    private final AttendTask attendTask;

    @GetMapping("/ms")
    public String test(){
        attendTask.uploadTask();
        return "ok";
    }
}
