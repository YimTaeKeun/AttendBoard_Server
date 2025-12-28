package com.ytk.project.AttendBoard.domain.auth.service;

import com.ytk.project.AttendBoard.domain.auth.dto.AuthDTOs;
import com.ytk.project.AttendBoard.domain.usr.dto.UserDTOs;
import com.ytk.project.AttendBoard.domain.usr.dto.UserMapper;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import com.ytk.project.AttendBoard.domain.usr.entity.UserRole;
import com.ytk.project.AttendBoard.domain.usr.repository.UserRepository;
import com.ytk.project.AttendBoard.domain.usr.service.UserService;
import com.ytk.project.AttendBoard.global.exception.BadRequestException;
import com.ytk.project.AttendBoard.global.jwt.token.TokenManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LoginRegisterService {
    private final Map<String, SocialLoginRegister> socialServices;
    private final UserRepository userRepository;
    private final UserService userService;
    private final UserMapper userMapper;
    private final TokenManager tokenManager;

    public AuthDTOs.AuthResponse loginOrRegister(AuthDTOs.SocialLoginRequest request){
        // 소셜 로그인 프로바이더 연결
        SocialLoginRegister loginService = getSocialLoginRegister(request.service());

        // 소셜 서비스를 이용한 사용자 정보 GET
        AuthDTOs.UserServiceResponse response = loginService.fetchUserInfo(request);

        // 소셜 로그인 된 사용자가 서비스 DB에 있는 사용자인지 확인
        // DB에 사용자가 없으면 회원가입 진행
        UserDTOs.UserServiceResponse dto = getOrUploadUser(
                request.service(),
                response
        );

        // 로그인 토큰 반환
        String accessToken = tokenManager.issueAccessToken(dto);
        String refreshToken = tokenManager.issueRefreshToken(dto);
        return new AuthDTOs.AuthResponse(
                new AuthDTOs.TokenResponse(accessToken, refreshToken)
        );
    }

    private SocialLoginRegister getSocialLoginRegister(String providerName){
        SocialLoginRegister socialLoginRegister = socialServices.get(providerName + "LoginRegister");
        if(socialLoginRegister == null) throw new BadRequestException("Social Service Bean Not Found.");
        return socialLoginRegister;
    }

    private UserDTOs.UserServiceResponse getOrUploadUser(String providerName, AuthDTOs.UserServiceResponse response){
        User user = userRepository.findBySocialUniqueIdAndRegisterService(providerName, response.socialUniqueId())
                .orElseGet(
                        () -> {
                            // 회원가입을 진행합니다.
                            return userService.save(
                                    new UserDTOs.saveUserDTO(
                                            UserRole.TEACHER, // 기본값은 Teacher
                                            response.userName(),
                                            response.socialUniqueId(),
                                            providerName
                                    )
                            );
                        }
                );
        return userMapper.toServiceDto(user);
    }
}
