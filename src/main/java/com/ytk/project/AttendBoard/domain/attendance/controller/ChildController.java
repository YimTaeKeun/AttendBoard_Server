package com.ytk.project.AttendBoard.domain.attendance.controller;

import com.ytk.project.AttendBoard.domain.attendance.dto.*;
import com.ytk.project.AttendBoard.domain.attendance.entity.Absence;
import com.ytk.project.AttendBoard.domain.attendance.entity.Child;
import com.ytk.project.AttendBoard.domain.attendance.entity.MidSchedule;
import com.ytk.project.AttendBoard.domain.attendance.entity.TodayCheckInOut;
import com.ytk.project.AttendBoard.domain.attendance.service.AbsService;
import com.ytk.project.AttendBoard.domain.attendance.service.MidScheduleService;
import com.ytk.project.AttendBoard.domain.attendance.service.TodayCheckIOService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/child")
@Tag(name = "아이들 관련 API")
public class ChildController {
    private final AbsService absService;
    private final MidScheduleService midScheduleService;
    private final TodayCheckIOService tCioService;
    private final TCIOMapper tcioMapper;
    private final ChildMapper childMapper;

    @Operation(
            summary = "센터 모든 아이들 조회",
            description = "센터 내 모든 아이들을 조회합니다."
    )
    @GetMapping("")
    public ResponseEntity<List<AttendanceDTOs.CommuteTimeDTO>> findAllUser(){
        List<AttendanceDTOs.CommuteTimeDTO> allChildrenDetailByCenter = absService.findAllChildrenDetailByCenter();
        return ResponseEntity.ok(allChildrenDetailByCenter);
    }

    @Operation(
            summary = "오늘 등하원 시간 조회",
            description = "결석, 변동 등하원 스케줄을 반영한 오늘 날짜의 등하원 스케줄을 가져옵니다."
    )
    @GetMapping("/today-time-table")
    public ResponseEntity<List<AttendanceDTOs.CheckInOutDTO>> getTodaySchedules(){
        List<AttendanceDTOs.CheckInOutDTO> response = absService.findAllTodayAttendChildren();
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "오늘 결석생 조회",
            description = "오늘 날짜의 결석생들을 조회합니다."
    )
    @GetMapping("/absence")
    public ResponseEntity<List<AttendanceDTOs.AbsenceDTO>> findTodayAbsenceChildren(){
        List<Absence> response = absService.findAllTodayAbsentChildren();
        List<AttendanceDTOs.AbsenceDTO> dto = childMapper.toAbsDto(response);
        return ResponseEntity.ok(dto);
    }


    @Operation(
            summary = "특정 아이의 등하원 스케줄을 설정",
            description = "특정 아이의 등하원 스케줄을 설정하거나 변경합니다.",
            responses = {@ApiResponse(responseCode = "201")}
    )
    @PostMapping("/{child_id}/schedule")
    public ResponseEntity<AttendanceDTOs.CommuteTimeDTO> setChildSchedule(
            @PathVariable("child_id") Long childId,
            @RequestBody AttendanceDTOs.ScheduleRequestDTo dto
            ){
        AttendanceDTOs.CommuteTimeDTO response = absService.createOrChangeCheckInOutTime(
                childId,
                dto.dayOfTheWeek(),
                dto.checkInTime(),
                dto.checkOutTime()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @Operation(
            summary = "특정 아이의 결석 날짜를 지정합니다.",
            description = "특정 아이의 결석 날짜를 지정합니다.",
            responses = {@ApiResponse(responseCode = "201")}
    )
    @PostMapping("/{child_id}/absence")
    public ResponseEntity<AttendanceDTOs.AbsenceDTO> addAbsence(
            @PathVariable("child_id") Long childId,
            @RequestBody AttendanceDTOs.AbsenceRequestDTO dto
            ){
        Absence responseRaw = absService.registerAbsence(
                childId, dto.startDate(), dto.endDate(), dto.memo()
        );
        AttendanceDTOs.AbsenceDTO response = childMapper.toAbsDto(responseRaw);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "결석 날짜 리스트",
            description = "특정 아이의 다가오는 결석 날짜들을 조회합니다."
    )
    @GetMapping("/{child_id}/absence")
    public ResponseEntity<List<AttendanceDTOs.AbsenceDTO>> getAbsList(@PathVariable("child_id") Long childId){
        List<Absence> responseRaw = absService.getChildModifiableAbsenceInfos(childId);
        List<AttendanceDTOs.AbsenceDTO> response = childMapper.toAbsDto(responseRaw);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "중간 스케줄 등록",
            description = "아이의 중간스케줄을 등록합니다.",
            responses = {@ApiResponse(responseCode = "201")}
    )
    @PostMapping("/{child_id}/mid")
    public ResponseEntity<MidScheduleDTOs.MidScheduleDTO> addMid(
            @PathVariable("child_id") Long childId,
            @RequestBody MidScheduleDTOs.MidScheduleRequestDTO dto
    ){
        MidSchedule responseRaw = midScheduleService.registerMidSchedule(
                childId,
                dto.dayOfTheWeek(),
                dto.startTime(),
                dto.endTime(),
                dto.memo()
        );
        MidScheduleDTOs.MidScheduleDTO response = childMapper.toMidScheduleDto(responseRaw);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "아이의 상세 정보 조회",
            description = "아이의 상세 정보를 조회합니다."
    )
    @GetMapping("/{child_id}")
    public ResponseEntity<AttendanceDTOs.ChildDetailDTO> getMid(@PathVariable("child_id") Long childId){
        AttendanceDTOs.ChildDetailDTO response = absService.getChildDetail(childId);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "원생 등록",
            description = "센터 원생을 등록합니다.",
            responses = {@ApiResponse(responseCode = "201")}
    )
    @PostMapping("")
    public ResponseEntity<AttendanceDTOs.ChildDTO> registerChild(@RequestBody AttendanceDTOs.ChildRegisterDTO dto){
        Child child = absService.registerChild(dto.name());
        AttendanceDTOs.ChildDTO childDTO = childMapper.toChildDto(child);
        return ResponseEntity.status(HttpStatus.CREATED).body(childDTO);
    }

    @Operation(
            summary = "임시 등/하원 등록",
            description = "임시 등/하원 정보를 등록합니다.",
            responses = {@ApiResponse(responseCode = "201")}
    )
    @PostMapping("/flx-com")
    public ResponseEntity<FlexibleCommuteDTOs.FlexibleCommuteDTO> registerFlexibleCommute(@RequestBody FlexibleCommuteDTOs.FlxComRequestDTO dto){
        TodayCheckInOut responseRaw = tCioService.registerOrChangeFlexibleCommuteTime(
                dto.childId(),
                dto.date(),
                dto.checkInOutType(),
                dto.time()
        );
        FlexibleCommuteDTOs.FlexibleCommuteDTO response = tcioMapper.toDTO(responseRaw);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "임시 등/하원 정보 삭제",
            description = "임시 등/하원 정보를 삭제 합니다.",
            responses = {@ApiResponse(responseCode = "204")}
    )
    @DeleteMapping("/flx-com/{flx_id}")
    public ResponseEntity<?> deleteFlexibleCommute(@PathVariable("flx_id") Long flxId){
        tCioService.deleteFlexibleCommuteTime(flxId);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "아이 정보 삭제",
            description = "아이 정보를 DB에서 삭제 진행합니다.",
            responses = {@ApiResponse(responseCode = "204")}
    )
    @DeleteMapping("/{child_id}")
    public ResponseEntity<?> deleteChild(@PathVariable("child_id") Long childId){
        absService.deleteChildById(childId);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "중간 스케줄 삭제",
            description = "중간 스케줄 정보를 삭제합니다.",
            responses = {@ApiResponse(responseCode = "204")}
    )
    @DeleteMapping("/mid/{midSchedule_id}")
    public ResponseEntity<?> deleteMidSchedule(@PathVariable("midSchedule_id") Long midScheduleId){
        midScheduleService.deleteById(midScheduleId);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "결석 정보 삭제",
            description = "학생의 결석 정보를 삭제합니다.",
            responses = {@ApiResponse(responseCode = "204")}
    )
    @DeleteMapping("/absence/{absence_id}")
    public ResponseEntity<?> deleteAbsence(@PathVariable("absence_id") Long absenceId){
        absService.deleteAbsenceById(absenceId);
        return ResponseEntity.noContent().build();
    }



}
