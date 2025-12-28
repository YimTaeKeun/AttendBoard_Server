package com.ytk.project.AttendBoard.global.jwt;

import com.ytk.project.AttendBoard.global.config.JwtConfiguration;
import com.ytk.project.AttendBoard.global.exception.UnAuthorizedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.assertj.core.api.Assertions.*;

@DisplayName("JwtUtil 테스트")
class JwtUtilTest {

    private JwtUtil jwtUtil;
    private JwtConfiguration jwtConfiguration;

    private static final String SECRET_KEY = "testSecretKeyForJwtTokenGenerationAndValidation1234567890";
    private static final String ISSUER = "test-issuer";
    private static final String ALG = "HS256";
    private static final String TYP = "JWT";

    @BeforeEach
    void setUp() {
        jwtConfiguration = new JwtConfiguration();
        jwtConfiguration.setSecretKey(SECRET_KEY);
        jwtConfiguration.setIssuer(ISSUER);
        jwtConfiguration.setAlg(ALG);
        jwtConfiguration.setTyp(TYP);

        jwtUtil = new JwtUtil(jwtConfiguration);
    }

    @Test
    @DisplayName("JWT 토큰을 성공적으로 생성한다")
    void generateJwt_Success() {
        // given
        Claims claims = Jwts.claims();
        claims.setSubject("testUser");
        claims.put("role", "TEACHER");

        // when
        String jwt = jwtUtil.generateJwt(claims);

        // then
        assertThat(jwt).isNotNull();
        assertThat(jwt.split("\\.")).hasSize(3); // header.payload.signature
    }

    @Test
    @DisplayName("생성된 JWT에 기본 클레임이 포함된다")
    void generateJwt_ContainsDefaultClaims() {
        // given
        Claims claims = Jwts.claims();
        claims.setSubject("testUser");

        // when
        String jwt = jwtUtil.generateJwt(claims);
        Claims verifiedClaims = jwtUtil.verifyJwt(jwt);

        // then
        assertThat(verifiedClaims.getIssuer()).isEqualTo(ISSUER);
        assertThat(verifiedClaims.getIssuedAt()).isNotNull();
        assertThat(verifiedClaims.getSubject()).isEqualTo("testUser");
    }

    @Test
    @DisplayName("유효한 JWT를 성공적으로 검증한다")
    void verifyJwt_ValidToken_Success() {
        // given
        Claims claims = Jwts.claims();
        claims.setSubject("testUser");
        claims.put("userId", 123L);
        String jwt = jwtUtil.generateJwt(claims);

        // when
        Claims verifiedClaims = jwtUtil.verifyJwt(jwt);

        // then
        assertThat(verifiedClaims.getSubject()).isEqualTo("testUser");
        assertThat(verifiedClaims.get("userId", Long.class)).isEqualTo(123L);
    }

    @Test
    @DisplayName("만료된 JWT 검증 시 예외가 발생한다")
    void verifyJwt_ExpiredToken_ThrowsException() {
        // given
        Claims claims = Jwts.claims();
        claims.setSubject("testUser");
        claims.setExpiration(new Date(System.currentTimeMillis() - 1000)); // 과거 시간
        String jwt = jwtUtil.generateJwt(claims);

        // when & then
        assertThatThrownBy(() -> jwtUtil.verifyJwt(jwt))
                .isInstanceOf(UnAuthorizedException.class);
    }

    @Test
    @DisplayName("변조된 JWT 검증 시 예외가 발생한다")
    void verifyJwt_TamperedToken_ThrowsException() {
        // given
        Claims claims = Jwts.claims();
        claims.setSubject("testUser");
        String jwt = jwtUtil.generateJwt(claims);
        String tamperedJwt = jwt.substring(0, jwt.length() - 5) + "XXXXX"; // 서명 변조

        // when & then
        assertThatThrownBy(() -> jwtUtil.verifyJwt(tamperedJwt))
                .isInstanceOf(UnAuthorizedException.class);
    }

    @Test
    @DisplayName("잘못된 형식의 JWT 검증 시 예외가 발생한다")
    void verifyJwt_InvalidFormat_ThrowsException() {
        // given
        String invalidJwt = "invalid.jwt.token";

        // when & then
        assertThatThrownBy(() -> jwtUtil.verifyJwt(invalidJwt))
                .isInstanceOf(UnAuthorizedException.class);
    }

    @Test
    @DisplayName("잘못된 issuer를 가진 JWT 검증 시 예외가 발생한다")
    void verifyJwt_InvalidIssuer_ThrowsException() {
        // given
        JwtConfiguration wrongConfig = new JwtConfiguration();
        wrongConfig.setSecretKey(SECRET_KEY);
        wrongConfig.setIssuer("wrong-issuer");
        wrongConfig.setAlg(ALG);
        wrongConfig.setTyp(TYP);

        JwtUtil wrongJwtUtil = new JwtUtil(wrongConfig);

        Claims claims = Jwts.claims();
        claims.setSubject("testUser");
        String jwt = wrongJwtUtil.generateJwt(claims);

        // when & then
        assertThatThrownBy(() -> jwtUtil.verifyJwt(jwt))
                .isInstanceOf(UnAuthorizedException.class)
                .hasMessageContaining("Invalid");
    }

    @Test
    @DisplayName("여러 커스텀 클레임을 포함한 JWT를 생성하고 검증한다")
    void generateAndVerifyJwt_WithMultipleClaims() {
        // given
        Claims claims = Jwts.claims();
        claims.setSubject("testUser");
        claims.put("userId", 123L);
        claims.put("role", "TEACHER");
        claims.put("email", "test@example.com");

        // when
        String jwt = jwtUtil.generateJwt(claims);
        Claims verifiedClaims = jwtUtil.verifyJwt(jwt);

        // then
        assertThat(verifiedClaims.getSubject()).isEqualTo("testUser");
        assertThat(verifiedClaims.get("userId", Long.class)).isEqualTo(123L);
        assertThat(verifiedClaims.get("role", String.class)).isEqualTo("TEACHER");
        assertThat(verifiedClaims.get("email", String.class)).isEqualTo("test@example.com");
    }

    @Test
    @DisplayName("다른 secretKey로 생성된 JWT는 검증에 실패한다")
    void verifyJwt_DifferentSecretKey_ThrowsException() {
        // given
        JwtConfiguration differentConfig = new JwtConfiguration();
        differentConfig.setSecretKey("differentSecretKeyForJwtTokenGenerationAndValidation123456");
        differentConfig.setIssuer(ISSUER);
        differentConfig.setAlg(ALG);
        differentConfig.setTyp(TYP);

        JwtUtil differentJwtUtil = new JwtUtil(differentConfig);

        Claims claims = Jwts.claims();
        claims.setSubject("testUser");
        String jwt = differentJwtUtil.generateJwt(claims);

        // when & then
        assertThatThrownBy(() -> jwtUtil.verifyJwt(jwt))
                .isInstanceOf(UnAuthorizedException.class);
    }
}