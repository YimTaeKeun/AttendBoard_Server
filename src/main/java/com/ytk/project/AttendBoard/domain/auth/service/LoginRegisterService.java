package com.ytk.project.AttendBoard.domain.auth.service;

import com.ytk.project.AttendBoard.domain.auth.dto.AuthDTOs;
import com.ytk.project.AttendBoard.domain.usr.dto.UserDTOs;
import com.ytk.project.AttendBoard.domain.usr.dto.UserMapper;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import com.ytk.project.AttendBoard.domain.usr.entity.UserRole;
import com.ytk.project.AttendBoard.domain.usr.repository.UserRepository;
import com.ytk.project.AttendBoard.domain.usr.service.UserService;
import com.ytk.project.AttendBoard.domain.usr.util.UserUtil;
import com.ytk.project.AttendBoard.global.exception.BadRequestException;
import com.ytk.project.AttendBoard.global.exception.UnAuthorizedException;
import com.ytk.project.AttendBoard.global.jwt.JwtUtil;
import com.ytk.project.AttendBoard.global.jwt.token.TOKEN_TYPE;
import com.ytk.project.AttendBoard.global.jwt.token.TokenManager;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoginRegisterService {
    // 최초 가입 시 기본 권한
    private final UserRole DEFAULT_USER_ROLE = UserRole.CUSTOMER;
    private final Map<String, SocialLoginRegister> socialServices;
    private final UserRepository userRepository;
    private final UserService userService;
    private final UserMapper userMapper;
    private final TokenManager tokenManager;
    private final JwtUtil jwtUtil;
    private final UserUtil userUtil;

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
                new AuthDTOs.TokenResponse(accessToken, refreshToken),
                new AuthDTOs.UserResponse(
                        dto.id(),
                        dto.username(),
                        dto.role()
                )
        );
    }

    public void logout(String refreshToken) {

        Claims claims = jwtUtil.verifyJwt(refreshToken); // 리프레시 토큰이 유효한가
        // 로그인한 사용자와 리프레시 토큰 소유자가 일치하는지 확인
        if(!userUtil.getAuthenticatedUser(UserDTOs.UserServiceResponse.class).id().equals(Long.parseLong(claims.getSubject()))) {
            log.warn("제3자에 의한 리프레시 토큰 사용");
            throw new UnAuthorizedException("Invalid Refresh Token");
        }
        // 리프레시 토큰 삭제
        tokenManager.deleteRefreshToken(refreshToken);
    }

    public AuthDTOs.AuthResponse refreshToken(String refreshToken) {
        log.info("OldRefreshToken: {}", refreshToken);
        Claims claims = tokenManager.verifyToken(refreshToken, TOKEN_TYPE.REFRESH_TOKEN);
        Long userId = Long.parseLong(claims.getSubject());
        // 기존 리프레시 토큰 삭제
        tokenManager.deleteRefreshToken(refreshToken);
        UserDTOs.UserServiceResponse userDTO = userService.findById(userId);
        // 새로운 액세스 리프레시 토큰 발급
        String accessTokenString = tokenManager.issueAccessToken(userDTO);
        String refreshTokenString = tokenManager.issueRefreshToken(userDTO);
        return new AuthDTOs.AuthResponse(
                new AuthDTOs.TokenResponse(accessTokenString, refreshTokenString),
                new AuthDTOs.UserResponse(
                        userDTO.id(),
                        userDTO.username(),
                        userDTO.role()
                )
        );
    }

    private SocialLoginRegister getSocialLoginRegister(String providerName){
        SocialLoginRegister socialLoginRegister = socialServices.get(providerName + "LoginRegister");
        if(socialLoginRegister == null) throw new BadRequestException("Social Service Bean Not Found.");
        return socialLoginRegister;
    }

    private UserDTOs.UserServiceResponse getOrUploadUser(String providerName, AuthDTOs.UserServiceResponse response){
        User user = userRepository.findBySocialUniqueId(response.socialUniqueId())
                .orElseGet(
                        () -> {
                            // 회원가입을 진행합니다.
                            log.debug("회원가입 진행....");
                            return userService.save(
                                    new UserDTOs.SaveUserDTO(
                                            DEFAULT_USER_ROLE,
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
