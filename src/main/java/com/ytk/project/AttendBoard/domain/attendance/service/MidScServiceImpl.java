package com.ytk.project.AttendBoard.domain.attendance.service;

import com.ytk.project.AttendBoard.domain.attendance.dto.AttendanceDTOs;
import com.ytk.project.AttendBoard.domain.attendance.dto.MidScheduleDTOs;
import com.ytk.project.AttendBoard.domain.attendance.entity.Child;
import com.ytk.project.AttendBoard.domain.attendance.entity.DayOfTheWeek;
import com.ytk.project.AttendBoard.domain.attendance.entity.MidSchedule;
import com.ytk.project.AttendBoard.domain.attendance.repository.ChildRepository;
import com.ytk.project.AttendBoard.domain.attendance.repository.ScheduleRepository;
import com.ytk.project.AttendBoard.global.exception.BadRequestException;
import com.ytk.project.AttendBoard.global.exception.ObjectNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MidScServiceImpl implements MidScheduleService{
    private final ScheduleRepository midScRepo;
    private final AbsService absService;
    private final ChildRepository childRepo;
    @Override
    public MidScheduleDTOs.MidScheduleDTO searchMidScheduleByChildId(Long childId) {
        MidSchedule schedule = midScRepo.findByChild_Id(childId).orElse(null);
        if (schedule == null) return null;
        AttendanceDTOs.ChildDTO child = absService.findById(childId);
        return new MidScheduleDTOs.MidScheduleDTO(
                child,
                schedule.getId(),
                schedule.getFixedScheduleStartTime(),
                schedule.getFixedScheduleEndTime()
        );
    }

    @Override
    @Transactional
    public MidScheduleDTOs.MidScheduleDTO registerMidSchedule(Long childId, DayOfTheWeek dayOfTheWeek, LocalTime fixedScheduleStartTime, LocalTime fixedScheduleEndTime) {
        Child child = childRepo.findById(childId).orElseThrow(() -> new ObjectNotFoundException("Id: " + childId + "에 해당하는 Child 엔티티가 없습니다."));
        // 혹시나 중복 시간 대에 스케줄이 있지는 않은지 탐색
        Optional<MidSchedule> overlapInstanceOp = midScRepo.findOverlapInstance(childId, dayOfTheWeek, fixedScheduleStartTime, fixedScheduleEndTime);
        if(overlapInstanceOp.isPresent()) throw new BadRequestException("시간이 겹치는 인스턴스가 있습니다. 존재하는 인스턴스를 수정하거나 시간 정보를 다시 설정하여 요청해주십시오.");

        // 인스턴스 제작
        MidSchedule saved = midScRepo.save(new MidSchedule(
                child,
                dayOfTheWeek,
                fixedScheduleStartTime,
                fixedScheduleEndTime
        ));
        return new MidScheduleDTOs.MidScheduleDTO(
                new AttendanceDTOs.ChildDTO(child.getId(), child.getChildName()),
                saved.getId(),
                saved.getFixedScheduleStartTime(),
                saved.getFixedScheduleEndTime()
        );
    }

    @Override
    public MidScheduleDTOs.MidScheduleDTO changeMidSchedule(Long midScheduleId, LocalTime fixedScheduleStartTime, LocalTime fixedScheduleEndTime) {
        MidSchedule entity = findById(midScheduleId);
        if(fixedScheduleStartTime != null) entity.setFixedScheduleStartTime(fixedScheduleStartTime);
        if(fixedScheduleEndTime != null) entity.setFixedScheduleEndTime(fixedScheduleEndTime);
        Child child = entity.getChild();
        AttendanceDTOs.ChildDTO childDTO = new AttendanceDTOs.ChildDTO(child.getId(), child.getChildName());
        return new MidScheduleDTOs.MidScheduleDTO(
                childDTO,
                entity.getId(),
                entity.getFixedScheduleStartTime(),
                entity.getFixedScheduleEndTime()
        );
    }

    @Override
    public void deleteById(Long id) {
        midScRepo.deleteById(id);
    }

    private MidSchedule findById(Long id) {
        return midScRepo.findById(id).orElseThrow(
                () -> new ObjectNotFoundException("id: "+ id + "에 해당하는 엔티티를 찾지 못헀습니다.")
        );
    }
}
