package com.ytk.project.AttendBoard.domain.usr.util;

import com.ytk.project.AttendBoard.domain.center.entity.Center;
import com.ytk.project.AttendBoard.domain.usr.dto.UserDTOs;
import com.ytk.project.AttendBoard.domain.usr.dto.UserMapper;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import com.ytk.project.AttendBoard.domain.usr.repository.UserRepository;
import com.ytk.project.AttendBoard.global.authentication.CustomUserDetails;
import com.ytk.project.AttendBoard.global.exception.BadRequestException;
import com.ytk.project.AttendBoard.global.exception.Forbidden;
import com.ytk.project.AttendBoard.global.exception.InternalServerException;
import com.ytk.project.AttendBoard.global.exception.UnAuthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * User Service 개발 혹은 타 서비스에서 사용하기 편리한 메서드들을 모아놓은 클래스입니다.
 * 필요 시에 적재적소에 활용할 수 있습니다.
 * */
@Component
@RequiredArgsConstructor
public class UserUtil {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    /**
     * 현재 로그인 된 사용자를 가져옵니다. 반환 객체는 AuthReturnType을 상속 받는 모든 클래스입니다.
     * */
    public <T extends AuthReturnType> T getAuthenticatedUser(Class<T> responseType) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null
                || authentication.getPrincipal() == null
                || !(authentication.getPrincipal() instanceof CustomUserDetails)) throw new UnAuthorizedException("Authentication Required");
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        // Custom User Details
        if(responseType.isAssignableFrom(CustomUserDetails.class)) return responseType.cast(userDetails);
        // User Entity
        else if(responseType.isAssignableFrom(User.class)) return responseType.cast(findUserById(Long.parseLong(userDetails.getId())));
        // User Service DTO
        else if(responseType.isAssignableFrom(UserDTOs.UserServiceResponse.class)) {
            return responseType.cast(
                    userMapper.toServiceDto(
                            findUserById(Long.parseLong(userDetails.getId()))
                    )
            );
        }

        throw new InternalServerException("TypeCasting Error");
    }

    private User findUserById(Long id){
        return userRepository.findById(id).orElseThrow(()->new UnAuthorizedException("User Not Found"));
    }

    /**
     * 유저가 소속된 센터를 가져옵니다.
     * */
    public Center getAffiliatedCenter(){
        CustomUserDetails authenticatedUser = getAuthenticatedUser(CustomUserDetails.class);
        Center center = authenticatedUser.getCenter();
        if(center == null) throw new BadRequestException("소속 센터를 찾을 수 없습니다.");
        return center;
    }

    /**
     * 접속 사용자가 관리자 권한을 가진 사용자인지 검사합니다.
     * */
    public void validateAdmin(){
        if(!getAuthenticatedUser(CustomUserDetails.class).isAdmin()) throw new Forbidden("허용되지 않은 접근");
    }

    /**
     * 접속 사용자가 선생 권한을 가진 사용자인지 검사합니다.
     * */
    public void validateTeacher(){
        if(!getAuthenticatedUser(CustomUserDetails.class).isTeacher()) throw new Forbidden("허용되지 않은 접근");
    }
}
