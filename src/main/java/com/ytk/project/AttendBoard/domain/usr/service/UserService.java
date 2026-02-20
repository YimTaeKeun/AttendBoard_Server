package com.ytk.project.AttendBoard.domain.usr.service;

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

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final CenterRepository centerRepo;
    private final UserUtil userUtil;

    /**
     * 유저 저장
     * */
    public User save(UserRole role, String username, String socialUniqueId, String registerService){
        // 유저 역할이 null로 입력이 된다면 기본 CUSTOMER로 설정
        return userRepository.save(
                new User(
                        (role == null) ? UserRole.CUSTOMER : role,
                        username,
                        socialUniqueId,
                        registerService
                )
        );
    }

    /**
     * 유저의 권한을 변경합니다.
     * */
    @Transactional
    public User changeRole(Long userId, UserRole role){
        userUtil.validateAdmin();
        User targetUser = userRepository.findById(userId).orElseThrow(() -> new ObjectNotFoundException("USER NOT FOUND"));
        targetUser.setRole(role);
        return targetUser;
    }

    // 유저 센터 소속 변경
    @Transactional
    public User registerOrChangeCenter(Long centerId){
        // 소속 센터 변경의 경우 관리자 이상 권한이 필요합니다.
        // 센터 정보를 등록합니다.
        Center center = centerRepo.findById(centerId)
                .orElseThrow(() -> new ObjectNotFoundException("CENTER NOT FOUND"));
        User user = userUtil.getAuthenticatedUser(User.class);
        if(user.getCenter() != null){
            // 소속 센터 변경
            userUtil.validateAdmin();
        }
        user.setCenter(center);
        userRepository.save(user);
        return user;
    }


    // 유저 회원 탈퇴
    public void deleteUser(){
        // 지금 로그인 된 유저 삭제
        User user = userUtil.getAuthenticatedUser(User.class);
        userRepository.delete(user);
    }

    // 타 회원 삭제
    public void deleteUser(Long userId){
        // 타 유저 삭제
        userUtil.validateAdmin();
        if(userRepository.findById(userId).isEmpty()) throw new ObjectNotFoundException("USER NOT FOUND");
        userRepository.deleteById(userId);
    }

    public User findById(Long id){
        return userUtil.findUserById(id);
    }

    public User getLoginUser(){
        return userUtil.getAuthenticatedUser(User.class);
    }
}
