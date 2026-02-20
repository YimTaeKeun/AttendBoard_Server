package com.ytk.project.AttendBoard.domain.admin.service;

import com.ytk.project.AttendBoard.domain.admin.entity.RequestMessage;
import com.ytk.project.AttendBoard.domain.admin.entity.RequestStatus;
import com.ytk.project.AttendBoard.domain.admin.entity.RequestType;
import com.ytk.project.AttendBoard.domain.admin.repository.RequestMessageRepository;
import com.ytk.project.AttendBoard.domain.center.entity.Center;
import com.ytk.project.AttendBoard.domain.center.repository.CenterRepository;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import com.ytk.project.AttendBoard.domain.usr.entity.UserRole;
import com.ytk.project.AttendBoard.domain.usr.repository.UserRepository;
import com.ytk.project.AttendBoard.domain.usr.util.UserUtil;
import com.ytk.project.AttendBoard.global.exception.ObjectNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final RequestMessageRepository reqRepo;
    private final UserRepository userRepo;
    private final CenterRepository centerRepo;
    private final UserUtil userUtil;
    // 기본 상태
    private final RequestStatus DEFAULT_STATUS = RequestStatus.PROCESSING;

    public RequestMessage registerRM(
            RequestType type,
            Long reqUserId,
            String memo
    ){
        User user = userRepo.findById(reqUserId)
                .orElseThrow(() -> new ObjectNotFoundException("User Not Found"));
        return reqRepo.save(new RequestMessage(
                type,
                user,
                DEFAULT_STATUS,
                memo
        ));
    }


    public RequestMessage getMessageDetail(Long reqId) {
        return findEntityById(reqId);
    }

    public List<RequestMessage> getAllRequestMessage(){
        userUtil.validateAdmin();
        return reqRepo.findAll();
    }

    @Transactional
    public RequestMessage changeStatus(Long reqId, RequestStatus status, String memo){
        userUtil.validateAdmin();
        RequestMessage entity = findEntityById(reqId);
        if(!memo.isEmpty()) entity.setMemo(memo);
        entity.setRequestStatus(status);
        return entity;
    }

    public List<User> getAllUser(){
        userUtil.validateAdmin();
        return userRepo.findAll();
    }

    private RequestMessage findEntityById(Long reqId){
        return reqRepo.findById(reqId).orElseThrow(
                () -> new ObjectNotFoundException("요청을 찾는데 실패했습니다.")
        );
    }

    // 특정 유저 상태 변경
    @Transactional
    public User changeUserInfo(Long userId, String username, Long centerId, UserRole role){
        userUtil.validateAdmin(); // 관리자인지 확인
        User user = userRepo.findById(userId).orElseThrow(
                () -> new ObjectNotFoundException("유저를 찾을 수 없습니다.")
        );
        Center center = (centerId == null) ? null : centerRepo.findById(centerId).orElseThrow(
                () -> new ObjectNotFoundException("센터를 찾을 수 없습니다.")
        );

        user.setUsername((username == null) ? user.getUsername() : username);
        user.setCenter((center == null) ? user.getCenter() : center);
        user.setRole((role == null) ? user.getRole() : role);

        return user;
    }

}
