package com.ytk.project.AttendBoard.global.jwt.token;

import com.ytk.project.AttendBoard.domain.usr.dto.UserDTOs;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import com.ytk.project.AttendBoard.domain.usr.entity.UserRole;
import com.ytk.project.AttendBoard.global.config.JwtConfiguration;
import com.ytk.project.AttendBoard.global.exception.UnAuthorizedException;
import com.ytk.project.AttendBoard.global.exception.ValidationException;
import com.ytk.project.AttendBoard.global.jwt.JwtUtil;
import com.ytk.project.AttendBoard.global.jwt.token.refresh.RefreshToken;
import com.ytk.project.AttendBoard.global.jwt.token.refresh.RefreshTokenRepository;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TokenManager 테스트")
class TokenManagerImplTest {

    @Mock
    private JwtConfiguration jwtConfiguration;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @InjectMocks
    private TokenManagerImpl tokenManager;

    private UserDTOs.UserServiceResponse testUserDTO;
    private User testUser;

    @BeforeEach
    void setUp() {
        testUserDTO = new UserDTOs.UserServiceResponse(
                1L,
                UserRole.TEACHER,
                "testUser",
                "test-social-id",
                "kakaoWeb",
                new UserDTOs.UserCenterDTO(
                        5L,
                        ""
                )
        );
        testUser = new User(
                UserRole.TEACHER,
                "testUser",
                "test-social-id",
                "kakaoWeb"
        );
    }

    @Test
    @DisplayName("액세스 토큰을 성공적으로 발급한다")
    void issueAccessToken_Success() {
        // given
        given(jwtConfiguration.getAccessTokenValidationPeriod()).willReturn(3600000L);
        String expectedToken = "access.token.jwt";
        given(jwtUtil.generateJwt(any(Claims.class))).willReturn(expectedToken);

        // when
        String actualToken = tokenManager.issueAccessToken(testUser);

        // then
        assertThat(actualToken).isEqualTo(expectedToken);
        verify(jwtUtil, times(1)).generateJwt(any(Claims.class));
    }

    @Test
    @DisplayName("리프레시 토큰을 성공적으로 발급하고 DB에 저장한다")
    void issueRefreshToken_Success() {
        // given
        given(jwtConfiguration.getRefreshTokenValidationPeriod()).willReturn(604800000L);
        String expectedToken = "refresh.token.jwt";
        given(jwtUtil.generateJwt(any(Claims.class))).willReturn(expectedToken);
        given(refreshTokenRepository.findByJti(anyString())).willReturn(null); // JTI 중복 없음

        // when
        String actualToken = tokenManager.issueRefreshToken(testUser);

        // then
        assertThat(actualToken).isEqualTo(expectedToken);
        verify(jwtUtil, times(1)).generateJwt(any(Claims.class));
        verify(refreshTokenRepository, times(1)).save(any(RefreshToken.class));
    }

    @Test
    @DisplayName("리프레시 토큰 발급 시 JTI 중복이 발생하면 재생성한다")
    void issueRefreshToken_JtiConflict_Regenerates() {
        // given
        given(jwtConfiguration.getRefreshTokenValidationPeriod()).willReturn(604800000L);
        String expectedToken = "refresh.token.jwt";
        given(jwtUtil.generateJwt(any(Claims.class))).willReturn(expectedToken);
        given(refreshTokenRepository.findByJti(anyString()))
                .willReturn(new RefreshToken("old.token", "duplicate-jti")) // 첫 번째 시도 - 중복
                .willReturn(null); // 두 번째 시도 - 성공

        // when
        String actualToken = tokenManager.issueRefreshToken(testUser);

        // then
        assertThat(actualToken).isEqualTo(expectedToken);
        verify(refreshTokenRepository, atLeast(2)).findByJti(anyString());
    }

    @Test
    @DisplayName("액세스 토큰을 성공적으로 검증한다")
    void verifyToken_AccessToken_Success() {
        // given
        String accessToken = "valid.access.token";
        Claims expectedClaims = mock(Claims.class);
        given(jwtUtil.verifyJwt(accessToken)).willReturn(expectedClaims);

        // when
        Claims actualClaims = tokenManager.verifyToken(accessToken, TOKEN_TYPE.ACCESS_TOKEN);

        // then
        assertThat(actualClaims).isEqualTo(expectedClaims);
        verify(jwtUtil, times(1)).verifyJwt(accessToken);
        verify(refreshTokenRepository, never()).findByRefreshToken(anyString());
    }

    @Test
    @DisplayName("리프레시 토큰을 성공적으로 검증한다")
    void verifyToken_RefreshToken_Success() {
        // given
        String refreshToken = "valid.refresh.token";
        Claims expectedClaims = mock(Claims.class);
        RefreshToken tokenEntity = new RefreshToken(refreshToken, "test-jti");

        given(refreshTokenRepository.findByRefreshToken(refreshToken)).willReturn(tokenEntity);
        given(jwtUtil.verifyJwt(refreshToken)).willReturn(expectedClaims);

        // when
        Claims actualClaims = tokenManager.verifyToken(refreshToken, TOKEN_TYPE.REFRESH_TOKEN);

        // then
        assertThat(actualClaims).isEqualTo(expectedClaims);
        verify(refreshTokenRepository, times(1)).findByRefreshToken(refreshToken);
        verify(jwtUtil, times(1)).verifyJwt(refreshToken);
    }

    @Test
    @DisplayName("DB에 없는 리프레시 토큰 검증 시 예외가 발생한다")
    void verifyToken_RefreshTokenNotInDB_ThrowsException() {
        // given
        String refreshToken = "invalid.refresh.token";
        given(refreshTokenRepository.findByRefreshToken(refreshToken)).willReturn(null);

        // when & then
        assertThatThrownBy(() -> tokenManager.verifyToken(refreshToken, TOKEN_TYPE.REFRESH_TOKEN))
                .isInstanceOf(UnAuthorizedException.class)
                .hasMessageContaining("INVALID");

        verify(jwtUtil, never()).verifyJwt(anyString());
    }

    @Test
    @DisplayName("리프레시 토큰을 성공적으로 삭제한다")
    void deleteRefreshToken_Success() {
        // given
        String refreshToken = "valid.refresh.token";
        String jti = "test-jti";

        Claims claims = mock(Claims.class);
        given(claims.getId()).willReturn(jti);
        given(jwtUtil.verifyJwt(refreshToken)).willReturn(claims);

        RefreshToken tokenEntity = new RefreshToken(refreshToken, jti);
        given(refreshTokenRepository.findByJti(jti)).willReturn(tokenEntity);

        // when
        tokenManager.deleteRefreshToken(refreshToken);

        // then
        verify(jwtUtil, times(1)).verifyJwt(refreshToken);
        verify(refreshTokenRepository, times(1)).findByJti(jti);
        verify(refreshTokenRepository, times(1)).delete(tokenEntity);
    }

    @Test
    @DisplayName("유효하지 않은 토큰 삭제 시 예외가 발생한다")
    void deleteRefreshToken_InvalidToken_ThrowsException() {
        // given
        String refreshToken = "invalid.token";
        given(jwtUtil.verifyJwt(refreshToken)).willThrow(new UnAuthorizedException("Invalid token"));

        // when & then
        assertThatThrownBy(() -> tokenManager.deleteRefreshToken(refreshToken))
                .isInstanceOf(UnAuthorizedException.class);

        verify(refreshTokenRepository, never()).findByJti(anyString());
        verify(refreshTokenRepository, never()).delete(any());
    }

    @Test
    @DisplayName("DB에 없는 리프레시 토큰 삭제 시 예외가 발생한다")
    void deleteRefreshToken_TokenNotInDB_ThrowsException() {
        // given
        String refreshToken = "valid.but.not.in.db.token";
        String jti = "test-jti";

        Claims claims = mock(Claims.class);
        given(claims.getId()).willReturn(jti);
        given(jwtUtil.verifyJwt(refreshToken)).willReturn(claims);
        given(refreshTokenRepository.findByJti(jti)).willReturn(null);

        // when & then
        assertThatThrownBy(() -> tokenManager.deleteRefreshToken(refreshToken))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Invalid refresh token");

        verify(refreshTokenRepository, never()).delete(any());
    }

    @Test
    @DisplayName("발급된 액세스 토큰의 만료시간이 올바르게 설정된다")
    void issueAccessToken_ExpirationTimeIsCorrect() {
        // given
        long validationPeriod = 3600000L;
        given(jwtConfiguration.getAccessTokenValidationPeriod()).willReturn(validationPeriod);
        given(jwtUtil.generateJwt(argThat(claims -> {
            long expectedExpTime = System.currentTimeMillis() + validationPeriod;
            long actualExpTime = claims.getExpiration().getTime();
            // 1초 오차 허용
            return Math.abs(actualExpTime - expectedExpTime) < 1000;
        }))).willReturn("token");

        // when
        tokenManager.issueAccessToken(testUser);

        // then
        verify(jwtUtil, times(1)).generateJwt(any(Claims.class));
    }

    @Test
    @DisplayName("발급된 리프레시 토큰의 만료시간이 올바르게 설정된다")
    void issueRefreshToken_ExpirationTimeIsCorrect() {
        // given
        long validationPeriod = 604800000L;
        given(jwtConfiguration.getRefreshTokenValidationPeriod()).willReturn(validationPeriod);
        given(refreshTokenRepository.findByJti(anyString())).willReturn(null);
        given(jwtUtil.generateJwt(argThat(claims -> {
            long expectedExpTime = System.currentTimeMillis() + validationPeriod;
            long actualExpTime = claims.getExpiration().getTime();
            // 1초 오차 허용
            return Math.abs(actualExpTime - expectedExpTime) < 1000;
        }))).willReturn("token");

        // when
        tokenManager.issueRefreshToken(testUser);

        // then
        verify(jwtUtil, times(1)).generateJwt(any(Claims.class));
    }

    @Test
    @DisplayName("발급된 토큰의 subject는 사용자 ID가 포함된다")
    void issueToken_SubjectContainsUserId() {
        // given
        given(jwtConfiguration.getAccessTokenValidationPeriod()).willReturn(3600000L);
        given(jwtUtil.generateJwt(argThat(claims ->
                claims.getSubject().equals(String.valueOf(testUser.getId()))
        ))).willReturn("token");

        // when
        tokenManager.issueAccessToken(testUser);

        // then
        verify(jwtUtil, times(1)).generateJwt(any(Claims.class));
    }
}
