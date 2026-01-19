package com.ytk.project.AttendBoard.domain.center.service;

import com.ytk.project.AttendBoard.domain.center.dto.CenterDTOs;
import com.ytk.project.AttendBoard.domain.center.dto.CenterMapper;
import com.ytk.project.AttendBoard.domain.center.entity.Center;
import com.ytk.project.AttendBoard.domain.center.repository.CenterRepository;
import com.ytk.project.AttendBoard.domain.usr.dto.UserDTOs;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import com.ytk.project.AttendBoard.domain.usr.entity.UserRole;
import com.ytk.project.AttendBoard.domain.usr.service.UserService;
import com.ytk.project.AttendBoard.global.exception.Forbidden;
import com.ytk.project.AttendBoard.global.exception.ObjectNotFoundException;
import com.ytk.project.AttendBoard.global.exception.UnAuthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.ytk.project.AttendBoard.domain.usr.entity.UserRole.*;

@Service
@RequiredArgsConstructor
public class CenterService {
    private final CenterRepository centerRepo;
    private final UserService userService;
    private final CenterMapper mapper;

    /**
     * 새로운 센터를 만듭니다.
     * */
    public CenterDTOs.CenterDTO createCenter(CenterDTOs.CreateCenterDTO dto){
        validateAdmin();
        Center center = centerRepo.save(mapper.toEntity(dto));
        return mapper.toDTO(center);
    }

    /**
     * 센터 엔티티를 수정합니다.
     * */
    public CenterDTOs.CenterDTO modifyCenter(Long centerId, CenterDTOs.UpdateCenterDTO dto){
        validateAdmin();
        Center center = centerRepo.findById(centerId).orElseThrow(
                () -> new ObjectNotFoundException("Center with id: " + centerId + " not found")
        );
        String name = dto.name();
        String address = dto.address();
        if(name != null && !name.isEmpty()) center.setCenterName(name);
        if(address != null && !address.isEmpty()) center.setCenterAddress(address);
        center = centerRepo.save(center);
        return mapper.toDTO(center);
    }

    /**
     * 특정 센터를 조회합니다.
     * */
    public CenterDTOs.CenterDTO findCenterById(Long centerId){
        Center center = centerRepo.findById(centerId).orElseThrow(
                () -> new ObjectNotFoundException("Center with id: " + centerId + " not found")
        );
        return mapper.toDTO(center);
    }

    /**
     * 모든 센터를 조회합니다.
     * */
    public List<CenterDTOs.CenterDTO> findAllCenter(){
        List<Center> centers = centerRepo.findAll();
        return mapper.toDTOs(centers);
    }

    /**
     * 센터를 삭제 합니다.
     * */
    public void deleteCenter(Long centerId){
        validateAdmin();
        Center center = centerRepo.findById(centerId).orElseThrow(
                () -> new ObjectNotFoundException("Center with id: " + centerId + " not found")
        );
        centerRepo.delete(center);
    }

    private void validateAdmin(){
        if(!isAdmin()) throw new Forbidden("승인되지 않은 유저 접근");
    }

    // 관리자인지 판단합니다.
    private boolean isAdmin(){
        return userService.getAuthenticatedUserDetails().isAdmin();
    }

}
