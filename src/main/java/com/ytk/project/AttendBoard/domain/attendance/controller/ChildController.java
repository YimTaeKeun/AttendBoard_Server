package com.ytk.project.AttendBoard.domain.attendance.controller;

import com.ytk.project.AttendBoard.domain.attendance.dto.AttendanceDTOs;
import com.ytk.project.AttendBoard.domain.attendance.service.AbsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/child")
@Tag(name = "아이들 관련 API")
public class ChildController {
    private final AbsService absService;

    @GetMapping("")
    public ResponseEntity<List<AttendanceDTOs.CommuteTimeDTO>> findAllUser(){
        List<AttendanceDTOs.CommuteTimeDTO> allChildrenDetailByCenter = absService.findAllChildrenDetailByCenter();
        return ResponseEntity.ok(allChildrenDetailByCenter);
    }
}
