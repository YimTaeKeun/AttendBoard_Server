package com.ytk.project.AttendBoard.domain.ai.tools;

import com.ytk.project.AttendBoard.domain.ai.dto.AiRequestDTOs;
import com.ytk.project.AttendBoard.domain.ai.dto.AiResponseDTOs;
import com.ytk.project.AttendBoard.domain.attendance.dto.*;
import com.ytk.project.AttendBoard.domain.attendance.entity.Absence;
import com.ytk.project.AttendBoard.domain.attendance.entity.Child;
import com.ytk.project.AttendBoard.domain.attendance.entity.MidSchedule;
import com.ytk.project.AttendBoard.domain.attendance.entity.TodayCheckInOut;
import com.ytk.project.AttendBoard.domain.attendance.service.AbsService;
import com.ytk.project.AttendBoard.domain.attendance.service.MidScheduleService;
import com.ytk.project.AttendBoard.domain.attendance.service.TodayCheckIOService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AiTools {
    private final AbsService attendanceService;
    private final TodayCheckIOService tCioService;
    private final MidScheduleService midScService;
    private final TCIOMapper tcioMapper;
    private final ChildMapper childMapper;

    /**
     * 이름을 바탕으로 아이를 탐색합니다.
     * */
    @Tool(description = "아이 이름을 바탕으로 아이 엔티티를 탐색합니다. 아이에 관련된 모든 요청에 앞서 해당 Tool이 먼저 실행되어야 합니다." +
            "Child 객체가 여러 건 조회된 경우, 반드시 사용자로부터 하나의 인스턴스로 특정될 수 있도록 하여야합니다.")
    public AiResponseDTOs.Response searchChildrenByName(AiRequestDTOs.SearchChildrenByNameDto dto){
        if (dto == null) return new AiResponseDTOs.Response("DTO가 null로 전달되었습니다.", null);
        List<Child> responseRaw = attendanceService.searchChildrenByName(dto.name());
        List<AttendanceDTOs.ChildDTO> response = childMapper.toChildDto(responseRaw);
        String resultMessage = (!response.isEmpty()) ? "총 " + response.size() + "개의 객체가 탐색되었습니다." : "해당 이름의 아이를 찾지 못했습니다.";
        return new AiResponseDTOs.Response(
                resultMessage,
                response
        );
    }

    /**
     * childId를 바탕으로 아이를 탐색합니다.
     * */
    @Tool(description = "'searchChildrenByName'을 통해서 얻어진 아이를 통해 특정 아이의 요일별 등하원 시간표를 가져옵니다.")
    public AiResponseDTOs.Response searchCommuteTimes(AiRequestDTOs.SearchChildByIdDto dto){
        if (dto == null) return new AiResponseDTOs.Response("DTO가 null로 전달되었습니다.", null);
        AttendanceDTOs.CommuteTimeDTO result = attendanceService.searchCommuteTimes(dto.childId());
        return new AiResponseDTOs.Response(
                null,
                result
        );
    }

    /**
     * 수정 가능한 결석 객체를 가져옵니다.
     * */
    @Tool(description = "특정 아이의 다가오는 결석들을 조회합니다. 해당 Tool은 결석 정보를 수정/삭제 Tool에 앞서 실행되어야 합니다. 해당 결석 정보에서 얻어지는 Id 값으로")
    public AiResponseDTOs.Response searchUpcomingAbsences(AiRequestDTOs.SearchChildByIdDto dto){
        if (dto == null) return new AiResponseDTOs.Response("DTO가 null로 전달되었습니다.", null);
        List<Absence> responseRaw = attendanceService.getChildModifiableAbsenceInfos(dto.childId());
        List<AttendanceDTOs.AbsenceDTO> response = childMapper.toAbsDto(responseRaw);
        String message = (!response.isEmpty()) ? "총 " + response.size() + "개의 객체가 탐색되었습니다." : "다가오는 결석 정보를 찾지 못했습니다.";
        return new AiResponseDTOs.Response(message, response);
    }

    /**
     * 임시 등하원 스케줄을 가져옵니다.
     * */
    @Tool(description = "특정 아이의 특정 날짜의 임시 등하원 스케줄을 가져옵니다.")
    public AiResponseDTOs.Response searchFlexibleCommuteInfo(AiRequestDTOs.CheckInOutDto dto){
        List<TodayCheckInOut> responseRaw = tCioService.getFlexibleCommuteTime(dto.childId(), dto.date());
        List<FlexibleCommuteDTOs.FlexibleCommuteDTO> response = tcioMapper.toDTO(responseRaw);
        String message = (!response.isEmpty()) ? "총 " + response.size() + "개의 객체가 탐색되었습니다." : "다가오는 결석 정보를 찾지 못했습니다.";
        return new AiResponseDTOs.Response(message, response);
    }

    /**
     * 아이의 중간 스케줄 정보를 가져옵니다.
     * */
    @Tool(description = "중간에 학원 등의 이유로 일시적으로 센터에서 벗어나는 '중간 스케줄'이 있는지 확인할 경우 사용합니다.")
    public AiResponseDTOs.Response searchMidScheduleInfo(AiRequestDTOs.SearchMidScheduleDto dto){
        if (dto == null) return new AiResponseDTOs.Response("DTO가 null로 전달되었습니다.", null);
        MidScheduleDTOs.MidScheduleListDTO result = midScService.searchMidScheduleByChildId(dto.childId());
        String message = (result == null) ? "해당 아이의 중간 스케줄이 존재하지 않습니다." : "조회되었습니다.";
        return new AiResponseDTOs.Response(message, result);
    }

    /**
     * 모든 아이들의 등하원 스케줄을 조회합니다.
     * */
    @Tool(description = "모든 아이들의 등하원 스케줄을 조회합니다.")
    public AiResponseDTOs.Response searchAllChildren(){
        List<AttendanceDTOs.CommuteTimeDTO> result = attendanceService.findAllChildrenDetailByCenter();
        String message = "조회 되었습니다.";
        return new AiResponseDTOs.Response(message, result);
    }

    /**
     * 아이 등록
     * */
    @Tool(description = "'searchChildrenByName' 메서드에서 아이를 찾지 못헀을 경우, 새로운 아이 등록을 진행합니다.")
    public AiResponseDTOs.Response registerChild(AiRequestDTOs.RegisterChildDto dto){
        if (dto == null) return new AiResponseDTOs.Response("DTO가 null로 전달되었습니다.", null);
        Child responseRaw = attendanceService.registerChild(dto.name());
        AttendanceDTOs.ChildDTO response = childMapper.toChildDto(responseRaw);
        String message = dto.name() + " 이름으로 새로운 아이가 등록되었습니다.";
        return new AiResponseDTOs.Response(message, response);
    }

    /**
     * 고정 등하원 시간 등록/수정
     * */
    @Tool(description = "해당 Tool에 앞서 'searchChildrenByName', 'registerChild' 이 두개의 Tool중 하나는 반드시 실행되어 Child 인스턴스가 특정된 상태여야 합니다." +
            "Child 인스턴스의 고정 등하원 스케줄을 등록/변경하도록 하는 Tool입니다.")
    public AiResponseDTOs.Response registerOrChangeChildCheckInOut(AiRequestDTOs.RegisterOrChangeCheckInOutDto dto){
        if (dto == null) return new AiResponseDTOs.Response("DTO가 null로 전달되었습니다.", null);
        AttendanceDTOs.CommuteTimeDTO result = attendanceService.createOrChangeCheckInOutTime(dto.childId(), dto.dayOfTheWeek(), dto.checkInTime(), dto.checkOutTime());
        String message = "아이의 스케줄이 변경되었습니다.";
        return new AiResponseDTOs.Response(message, result);
    }

    /**
     * 임시 등하원 시간 등록/수정
     * */
    @Tool(description = "임시 등하원 시간을 등록/수정 합니다.")
    public AiResponseDTOs.Response registerOrChangeFlexibleCommute(AiRequestDTOs.RegisterCheckInOutDto dto){
        TodayCheckInOut responseRaw = tCioService.registerOrChangeFlexibleCommuteTime(
                dto.childId(),
                dto.date(),
                dto.type(),
                dto.time()
        );
        FlexibleCommuteDTOs.FlexibleCommuteDTO tCioDto = tcioMapper.toDTO(responseRaw);
        String message = "아이의 임시 스케줄이 등록/변경되었습니다.";
        return new AiResponseDTOs.Response(message, tCioDto);
    }

    /**
     * 결석 등록
     * */
    @Tool(description = "아이의 결석을 등록합니다.")
    public AiResponseDTOs.Response registerAbsence(AiRequestDTOs.RegisterAbsenceDto dto){
        if (dto == null) return new AiResponseDTOs.Response("DTO가 null로 전달되었습니다.", null);
        Absence responseRaw = attendanceService.registerAbsence(dto.childId(), dto.startDate(), dto.endDate(), dto.memo());
        String message = "결석이 등록되었습니다.";
        AttendanceDTOs.AbsenceDTO response = childMapper.toAbsDto(responseRaw);
        return new AiResponseDTOs.Response(message, response);

    }

    /**
     * 중간 스케줄 등록
     * */
    @Tool(description = "중간에 학원 등의 이유로 일시적으로 센터에서 벗어나는 '중간 스케줄' 엔티티를 등록하기 위해 사용합니다.")
    public AiResponseDTOs.Response registerMidSchedule(AiRequestDTOs.RegisterMidScheduleDto dto){
        if (dto == null) return new AiResponseDTOs.Response("DTO가 null로 전달되었습니다.", null);
        MidSchedule responseRaw = midScService.registerMidSchedule(dto.childId(), dto.dayOfTheWeek(), dto.fixedScheduleStartTime(), dto.fixedScheduleEndTime(), dto.memo());
        MidScheduleDTOs.MidScheduleDTO response = childMapper.toMidScheduleDto(responseRaw);
        String message = "등록되었습니다.";
        return new AiResponseDTOs.Response(message, response);
    }

    /**
     * 중간 스케줄 변경
     * */
    @Tool(description = "중간에 학원 등의 이유로 일시적으로 센터에서 벗어나는 '중간 스케줄'이 있을 경우 해당 엔티티 정보를 변경하기 위해 사용합니다.")
    public AiResponseDTOs.Response changeMidSchedule(AiRequestDTOs.ChangeMidScheduleDto dto){
        if (dto == null) return new AiResponseDTOs.Response("DTO가 null로 전달되었습니다.", null);
        MidSchedule responseRaw = midScService.changeMidSchedule(dto.MidScheduleId(), dto.fixedScheduleStartTime(), dto.fixedScheduleEndTime(), dto.memo());
        MidScheduleDTOs.MidScheduleDTO response = childMapper.toMidScheduleDto(responseRaw);
        String message = "변경되었습니다.";
        return new AiResponseDTOs.Response(message, response);
    }

    /**
     * 아이 객체 삭제
     * */
    @Tool(description = "아이 인스턴스를 삭제합니다.")
    public AiResponseDTOs.Response deleteChildById(AiRequestDTOs.SearchChildByIdDto dto){
        if (dto == null) return new AiResponseDTOs.Response("DTO가 null로 전달되었습니다.", null);
        attendanceService.deleteChildById(dto.childId());
        String message = "아이 인스턴스 삭제가 완료되었습니다. result 값은 null입니다.";
        return new AiResponseDTOs.Response(message, null);
    }

    /**
     * 결석 객체 삭제
     * */
    @Tool(description = "해당 Tool은 반드시 'searchUpcomingAbsences'이 먼저 실행된 후 실행하여야 합니다. 결석 정보를 삭제합니다.")
    public AiResponseDTOs.Response deleteAbsenceById(AiRequestDTOs.DeleteAbsence dto){
        if (dto == null) return new AiResponseDTOs.Response("DTO가 null로 전달되었습니다.", null);
        attendanceService.deleteAbsenceById(dto.absenceId());
        String message = "결석 정보가 삭제되었습니다. result 값은 null입니다.";
        return new AiResponseDTOs.Response(message, null);
    }

    /**
     * 유동 스케줄 삭제
     * */
    @Tool(description = "특정 날짜의 임시 등하원 정보를 삭제합니다. 등원/하원에 따라 삭제를 진행할 수 있습니다.")
    public AiResponseDTOs.Response deleteFlexibleCommuteTime(AiRequestDTOs.DeleteFlexibleCommuteDTO dto) {
        if (dto == null) return new AiResponseDTOs.Response("DTO가 null로 전달되었습니다.", null);
        tCioService.deleteFlexibleCommuteTime(dto.todayCheckInOutId());
        String message = "해당 날짜의 임시 등하원 정보가 삭제되었습니다. result 값은 null입니다.";
        return new AiResponseDTOs.Response(message, null);
    }

    /**
     * 중간 스케줄 삭제
     * */
    @Tool(description = "중간에 학원 등의 이유로 일시적으로 센터에서 벗어나는 '중간 스케줄'이 있을 경우 해당 엔티티를 삭제하기 위해 사용합니다.")
    public AiResponseDTOs.Response deleteMidSchedule(AiRequestDTOs.DeleteMidScheduleDTO dto) {
        if (dto == null) return new AiResponseDTOs.Response("DTO가 null로 전달되었습니다.", null);
        midScService.deleteById(dto.MidScheduleId());
        String message = "성공적으로 삭제되었습니다.";
        return new AiResponseDTOs.Response(message, null);
    }
}
