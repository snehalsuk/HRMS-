package com.hrms.service;

import com.hrms.dto.auth.LoginRequest;
import com.hrms.entity.RefreshToken;
import com.hrms.entity.Role;
import com.hrms.entity.User;
import com.hrms.entity.UserStatus;
import com.hrms.exception.InvalidCredentialsException;
import com.hrms.repository.EmployeeRepository;
import com.hrms.repository.RefreshTokenRepository;
import com.hrms.repository.UserRepository;
import com.hrms.security.JwtService;
import com.hrms.security.QrCodeService;
import com.hrms.security.TotpService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private TotpService totpService;

    @Mock
    private QrCodeService qrCodeService;

    private AuthService authService;

    private User activeUser;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                userRepository, employeeRepository, refreshTokenRepository, passwordEncoder, jwtService, totpService, qrCodeService);

        activeUser = new User();
        activeUser.setId(1L);
        activeUser.setUsername("jsmith");
        activeUser.setEmail("employee@hrms.local");
        activeUser.setPasswordHash("hashed-password");
        activeUser.setRole(Role.EMPLOYEE);
        activeUser.setStatus(UserStatus.ACTIVE);
    }

    @Test
    void login_withValidCredentials_returnsAccessAndRefreshTokens() {
        LoginRequest request = new LoginRequest("jsmith", "Password@123");

        when(userRepository.findByUsername("jsmith")).thenReturn(Optional.of(activeUser));
        when(passwordEncoder.matches("Password@123", "hashed-password")).thenReturn(true);
        when(jwtService.generateAccessToken(1L, "jsmith", "EMPLOYEE")).thenReturn("access-token-value");
        when(jwtService.generateRawRefreshToken()).thenReturn("raw-refresh-token");
        when(jwtService.hashRefreshToken("raw-refresh-token")).thenReturn("hashed-refresh-token");
        when(jwtService.getRefreshTokenExpirationMs()).thenReturn(604_800_000L);
        when(jwtService.getAccessTokenExpirationMs()).thenReturn(900_000L);
        when(employeeRepository.findByUserId(1L)).thenReturn(Optional.empty());

        AuthService.AuthResult result = authService.login(request);

        assertThat(result.response().accessToken()).isEqualTo("access-token-value");
        assertThat(result.rawRefreshToken()).isEqualTo("raw-refresh-token");
        assertThat(result.response().user().username()).isEqualTo("jsmith");
        assertThat(result.response().user().role()).isEqualTo("EMPLOYEE");

        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(captor.capture());
        assertThat(captor.getValue().getTokenHash()).isEqualTo("hashed-refresh-token");
        assertThat(captor.getValue().isRevoked()).isFalse();
    }

    @Test
    void login_withWrongPassword_throwsInvalidCredentials() {
        LoginRequest request = new LoginRequest("jsmith", "wrong-password");

        when(userRepository.findByUsername("jsmith")).thenReturn(Optional.of(activeUser));
        when(passwordEncoder.matches("wrong-password", "hashed-password")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(InvalidCredentialsException.class);

        verify(refreshTokenRepository, never()).save(any());
    }

    @Test
    void login_withUnknownUsername_throwsInvalidCredentials() {
        LoginRequest request = new LoginRequest("ghost", "whatever");

        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void login_withSuspendedAccount_throwsInvalidCredentials() {
        activeUser.setStatus(UserStatus.SUSPENDED);
        LoginRequest request = new LoginRequest("jsmith", "Password@123");

        when(userRepository.findByUsername("jsmith")).thenReturn(Optional.of(activeUser));
        when(passwordEncoder.matches("Password@123", "hashed-password")).thenReturn(true);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(InvalidCredentialsException.class);

        verify(refreshTokenRepository, never()).save(any());
    }

    @Test
    void refresh_withValidToken_rotatesTokenAndReturnsNewPair() {
        RefreshToken stored = new RefreshToken();
        stored.setId(10L);
        stored.setUser(activeUser);
        stored.setTokenHash("old-hash");
        stored.setExpiresAt(Instant.now().plusSeconds(3600));
        stored.setRevoked(false);

        when(jwtService.hashRefreshToken("old-raw-token")).thenReturn("old-hash");
        when(refreshTokenRepository.findByTokenHash("old-hash")).thenReturn(Optional.of(stored));
        when(jwtService.generateAccessToken(any(), anyString(), anyString())).thenReturn("new-access-token");
        when(jwtService.generateRawRefreshToken()).thenReturn("new-raw-token");
        when(jwtService.hashRefreshToken("new-raw-token")).thenReturn("new-hash");
        when(jwtService.getRefreshTokenExpirationMs()).thenReturn(604_800_000L);
        when(jwtService.getAccessTokenExpirationMs()).thenReturn(900_000L);
        when(employeeRepository.findByUserId(1L)).thenReturn(Optional.empty());

        AuthService.AuthResult result = authService.refresh("old-raw-token");

        assertThat(result.rawRefreshToken()).isEqualTo("new-raw-token");
        assertThat(result.response().accessToken()).isEqualTo("new-access-token");
        assertThat(stored.isRevoked()).isTrue();
        verify(refreshTokenRepository, times(2)).save(any());
    }

    @Test
    void refresh_withRevokedToken_throwsInvalidCredentials() {
        RefreshToken stored = new RefreshToken();
        stored.setUser(activeUser);
        stored.setTokenHash("hash");
        stored.setExpiresAt(Instant.now().plusSeconds(3600));
        stored.setRevoked(true);

        when(jwtService.hashRefreshToken("raw-token")).thenReturn("hash");
        when(refreshTokenRepository.findByTokenHash("hash")).thenReturn(Optional.of(stored));

        assertThatThrownBy(() -> authService.refresh("raw-token"))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void refresh_withExpiredToken_throwsInvalidCredentials() {
        RefreshToken stored = new RefreshToken();
        stored.setUser(activeUser);
        stored.setTokenHash("hash");
        stored.setExpiresAt(Instant.now().minusSeconds(60));
        stored.setRevoked(false);

        when(jwtService.hashRefreshToken("raw-token")).thenReturn("hash");
        when(refreshTokenRepository.findByTokenHash("hash")).thenReturn(Optional.of(stored));

        assertThatThrownBy(() -> authService.refresh("raw-token"))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void refresh_withUnknownToken_throwsInvalidCredentials() {
        when(jwtService.hashRefreshToken("unknown")).thenReturn("unknown-hash");
        when(refreshTokenRepository.findByTokenHash("unknown-hash")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.refresh("unknown"))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void logout_withKnownToken_marksItRevoked() {
        RefreshToken stored = new RefreshToken();
        stored.setUser(activeUser);
        stored.setTokenHash("hash");
        stored.setRevoked(false);

        when(jwtService.hashRefreshToken("raw-token")).thenReturn("hash");
        when(refreshTokenRepository.findByTokenHash("hash")).thenReturn(Optional.of(stored));

        authService.logout("raw-token");

        assertThat(stored.isRevoked()).isTrue();
        verify(refreshTokenRepository).save(stored);
    }

    @Test
    void logout_withBlankToken_doesNothing() {
        authService.logout("");

        verify(refreshTokenRepository, never()).findByTokenHash(anyString());
        verify(refreshTokenRepository, never()).save(any());
    }

    @Test
    void login_withMfaEnabled_returnsChallengeInsteadOfTokens() {
        activeUser.setMfaEnabled(true);
        activeUser.setMfaSecret("SECRET");
        LoginRequest request = new LoginRequest("jsmith", "Password@123");

        when(userRepository.findByUsername("jsmith")).thenReturn(Optional.of(activeUser));
        when(passwordEncoder.matches("Password@123", "hashed-password")).thenReturn(true);
        when(jwtService.generateMfaChallengeToken(1L, "jsmith")).thenReturn("mfa-challenge-token");

        AuthService.AuthResult result = authService.login(request);

        assertThat(result.mfaRequired()).isTrue();
        assertThat(result.mfaToken()).isEqualTo("mfa-challenge-token");
        assertThat(result.response()).isNull();
        verify(refreshTokenRepository, never()).save(any());
    }

    @Test
    void verifyMfaAndLogin_withValidCode_returnsTokens() {
        activeUser.setMfaEnabled(true);
        activeUser.setMfaSecret("SECRET");

        when(jwtService.validateMfaChallengeToken("mfa-challenge-token")).thenReturn("jsmith");
        when(userRepository.findByUsername("jsmith")).thenReturn(Optional.of(activeUser));
        when(totpService.verifyCode("SECRET", "123456")).thenReturn(true);
        when(jwtService.generateAccessToken(1L, "jsmith", "EMPLOYEE")).thenReturn("access-token-value");
        when(jwtService.generateRawRefreshToken()).thenReturn("raw-refresh-token");
        when(jwtService.hashRefreshToken("raw-refresh-token")).thenReturn("hashed-refresh-token");
        when(jwtService.getRefreshTokenExpirationMs()).thenReturn(604_800_000L);
        when(jwtService.getAccessTokenExpirationMs()).thenReturn(900_000L);
        when(employeeRepository.findByUserId(1L)).thenReturn(Optional.empty());

        AuthService.AuthResult result = authService.verifyMfaAndLogin("mfa-challenge-token", "123456");

        assertThat(result.mfaRequired()).isFalse();
        assertThat(result.response().accessToken()).isEqualTo("access-token-value");
        assertThat(result.rawRefreshToken()).isEqualTo("raw-refresh-token");
    }

    @Test
    void verifyMfaAndLogin_withInvalidCode_throwsInvalidCredentials() {
        activeUser.setMfaEnabled(true);
        activeUser.setMfaSecret("SECRET");

        when(jwtService.validateMfaChallengeToken("mfa-challenge-token")).thenReturn("jsmith");
        when(userRepository.findByUsername("jsmith")).thenReturn(Optional.of(activeUser));
        when(totpService.verifyCode("SECRET", "000000")).thenReturn(false);

        assertThatThrownBy(() -> authService.verifyMfaAndLogin("mfa-challenge-token", "000000"))
                .isInstanceOf(InvalidCredentialsException.class);

        verify(refreshTokenRepository, never()).save(any());
    }

    @Test
    void verifyMfaAndLogin_withExpiredChallengeToken_throwsInvalidCredentials() {
        when(jwtService.validateMfaChallengeToken("expired-token")).thenThrow(new RuntimeException("expired"));

        assertThatThrownBy(() -> authService.verifyMfaAndLogin("expired-token", "123456"))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
