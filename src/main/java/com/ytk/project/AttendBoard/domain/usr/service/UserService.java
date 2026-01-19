package com.ytk.project.AttendBoard.domain.usr.service;

import com.ytk.project.AttendBoard.domain.center.entity.Center;
import com.ytk.project.AttendBoard.domain.center.repository.CenterRepository;
import com.ytk.project.AttendBoard.domain.center.service.CenterService;
import com.ytk.project.AttendBoard.domain.usr.dto.UserDTOs;
import com.ytk.project.AttendBoard.domain.usr.dto.UserMapper;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import com.ytk.project.AttendBoard.domain.usr.entity.UserRole;
import com.ytk.project.AttendBoard.domain.usr.repository.UserRepository;
import com.ytk.project.AttendBoard.global.authentication.CustomUserDetails;
import com.ytk.project.AttendBoard.global.exception.Forbidden;
import com.ytk.project.AttendBoard.global.exception.ObjectNotFoundException;
import com.ytk.project.AttendBoard.global.exception.UnAuthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final CenterRepository centerRepo;
    private final UserMapper mapper;

    public User save(UserDTOs.SaveUserDTO dto){
        // 유저 역할이 null로 입력이 된다면 기본 CUSTOMER로 설정
        if(dto.role() == null) dto = new UserDTOs.SaveUserDTO(
                UserRole.CUSTOMER,
                dto.username(),
                dto.socialUniqueId(),
                dto.registerService());

        return userRepository.save(
                mapper.toEntity(dto)
        );
    }

    // 유저 권한 변경
    @Transactional
    public UserDTOs.ResponseUserDTO changeRole(Long userId, UserRole role){
        validateAdmin();
        User targetUser = userRepository.findById(userId).orElseThrow(() -> new ObjectNotFoundException("USER NOT FOUND"));
        targetUser.setRole(role);
        return mapper.toResponseDto(targetUser);
    }

    // 유저 센터 소속 변경
    @Transactional
    public UserDTOs.ResponseUserDTO registerOrChangeCenter(Long centerId){
        // 소속 센터 변경의 경우 관리자 이상 권한이 필요합니다.
        // 센터 정보를 등록합니다.
        Center center = centerRepo.findById(centerId)
                .orElseThrow(() -> new ObjectNotFoundException("CENTER NOT FOUND"));
        User user = getAuthenticatedUser();
        if(user.getCenter() != null){
            // 소속 센터 변경
            validateAdmin();
        }
        user.setCenter(center);
        return mapper.toResponseDto(userRepository.save(user));
    }


    // 유저 회원 탈퇴
    public void deleteUser(){
        // 지금 로그인 된 유저 삭제
        User user = getAuthenticatedUser();
        userRepository.delete(user);
    }

    // 타 회원 삭제
    public void deleteUser(Long userId){
        // 타 유저 삭제
        validateAdmin();
        if(userRepository.findById(userId).isEmpty()) throw new ObjectNotFoundException("USER NOT FOUND");
        userRepository.deleteById(userId);
    }

    public UserDTOs.UserServiceResponse findById(Long id){
        return mapper.toServiceDto(userRepository.findById(id).orElseThrow(
                () -> new ObjectNotFoundException("USER NOT FOUND")
        ));
    }

    private void validateAdmin(){
        if(!getAuthenticatedUserDetails().isAdmin()) throw new Forbidden("허용되지 않은 접근");
    }

    public UserDTOs.UserServiceResponse getLoginUser(){
        return mapper.toServiceDto(getAuthenticatedUser());
    }

    public User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null
                || authentication.getPrincipal() == null
                || !(authentication.getPrincipal() instanceof CustomUserDetails)) throw new UnAuthorizedException("Authentication Required");
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        return userRepository.findById(Long.parseLong(userDetails.getId())).orElse(null);
    }

    public CustomUserDetails getAuthenticatedUserDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null
                || authentication.getPrincipal() == null
                || !(authentication.getPrincipal() instanceof CustomUserDetails)) throw new UnAuthorizedException("Authentication Required");
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        return userDetails;
    }

    public Center getUsersCenter(){
        CustomUserDetails authenticatedUser = getAuthenticatedUserDetails();
        return authenticatedUser.getCenter();
    }
}
