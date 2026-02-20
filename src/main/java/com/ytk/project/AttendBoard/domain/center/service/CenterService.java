package com.ytk.project.AttendBoard.domain.center.service;

import com.ytk.project.AttendBoard.domain.center.dto.CenterMapper;
import com.ytk.project.AttendBoard.domain.center.entity.Center;
import com.ytk.project.AttendBoard.domain.center.repository.CenterRepository;
import com.ytk.project.AttendBoard.domain.usr.util.UserUtil;
import com.ytk.project.AttendBoard.global.exception.ObjectNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CenterService {
    private final CenterRepository centerRepo;
    private final CenterMapper mapper;
    private final UserUtil userUtil;

    /**
     * 새로운 센터를 만듭니다.
     * */
    public Center createCenter(String name, String address){
        userUtil.validateAdmin();
        return centerRepo.save(new Center(name, address));
    }

    /**
     * 센터 엔티티를 수정합니다.
     * */
    public Center modifyCenter(Long centerId, String name, String address){
        userUtil.validateAdmin();
        Center center = centerRepo.findById(centerId).orElseThrow(
                () -> new ObjectNotFoundException("Center with id: " + centerId + " not found")
        );
        if(name != null && !name.isEmpty()) center.setCenterName(name);
        if(address != null && !address.isEmpty()) center.setCenterAddress(address);
        center = centerRepo.save(center);
        return center;
    }

    /**
     * 특정 센터를 조회합니다.
     * */
    public Center findCenterById(Long centerId){
        return centerRepo.findById(centerId).orElseThrow(
                () -> new ObjectNotFoundException("Center with id: " + centerId + " not found")
        );
    }

    /**
     * 모든 센터를 조회합니다.
     * */
    public List<Center> findAllCenter(){
        return centerRepo.findAll();
    }

    /**
     * 센터를 삭제 합니다.
     * */
    public void deleteCenter(Long centerId){
        userUtil.validateAdmin();
        Center center = centerRepo.findById(centerId).orElseThrow(
                () -> new ObjectNotFoundException("Center with id: " + centerId + " not found")
        );
        centerRepo.delete(center);
    }

}
