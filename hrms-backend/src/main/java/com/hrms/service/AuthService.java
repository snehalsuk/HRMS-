package com.hrms.service;

import com.hrms.dto.auth.LoginRequest;
import com.hrms.dto.auth.LoginResponse;
import com.hrms.dto.auth.MfaSetupResponse;
import com.hrms.entity.Employee;
import com.hrms.entity.RefreshToken;
import com.hrms.entity.User;
import com.hrms.exception.BadRequestException;
import com.hrms.exception.InvalidCredentialsException;
import com.hrms.repository.EmployeeRepository;
import com.hrms.repository.RefreshTokenRepository;
import com.hrms.repository.UserRepository;
import com.hrms.security.JwtService;
import com.hrms.security.QrCodeService;
import com.hrms.security.TotpService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TotpService totpService;
    private final QrCodeService qrCodeService;

    public AuthService(
            UserRepository userRepository,
            EmployeeRepository employeeRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            TotpService totpService,
            QrCodeService qrCodeService
    ) {
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.totpService = totpService;
        this.qrCodeService = qrCodeService;
    }

    public record AuthResult(boolean mfaRequired, String mfaToken, LoginResponse response, String rawRefreshToken) {
        static AuthResult tokens(LoginResponse response, String rawRefreshToken) {
            return new AuthResult(false, null, response, rawRefreshToken);
        }

        static AuthResult mfaChallenge(String mfaToken) {
            return new AuthResult(true, mfaToken, null, null);
        }
    }

    @Transactional
    public AuthResult login(LoginRequest request) {
        User user = userRepository.findByUsername(request.usernameOrEmail())
                .or(() -> userRepository.findByEmail(request.usernameOrEmail()))
                .orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid username or password");
        }

        if (user.getStatus() != com.hrms.entity.UserStatus.ACTIVE) {
            throw new InvalidCredentialsException("Account is not active");
        }

        if (user.isMfaEnabled()) {
            return AuthResult.mfaChallenge(jwtService.generateMfaChallengeToken(user.getId(), user.getUsername()));
        }

        return issueTokens(user);
    }

    @Transactional
    public AuthResult verifyMfaAndLogin(String mfaToken, String code) {
        String username;
        try {
            username = jwtService.validateMfaChallengeToken(mfaToken);
        } catch (Exception ex) {
            throw new InvalidCredentialsException("MFA challenge has expired or is invalid; please log in again");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid MFA session"));

        if (!user.isMfaEnabled() || user.getMfaSecret() == null) {
            throw new InvalidCredentialsException("MFA is not enabled for this account");
        }

        if (!totpService.verifyCode(user.getMfaSecret(), code)) {
            throw new InvalidCredentialsException("Invalid or expired authentication code");
        }

        return issueTokens(user);
    }

    @Transactional
    public AuthResult refresh(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new InvalidCredentialsException("Missing refresh token");
        }

        String hash = jwtService.hashRefreshToken(rawRefreshToken);
        RefreshToken stored = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid refresh token"));

        if (stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now())) {
            throw new InvalidCredentialsException("Refresh token expired or revoked");
        }

        stored.setRevoked(true);
        refreshTokenRepository.save(stored);

        return issueTokens(stored.getUser());
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        String hash = jwtService.hashRefreshToken(rawRefreshToken);
        refreshTokenRepository.findByTokenHash(hash).ifPresent(token -> {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
        });
    }

    @Transactional
    public MfaSetupResponse setupMfa(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));

        String secret = totpService.generateSecret();
        user.setMfaSecret(secret);
        user.setMfaEnabled(false);
        userRepository.save(user);

        String otpAuthUri = totpService.buildOtpAuthUri(secret, user.getUsername(), "HRMS");
        return new MfaSetupResponse(secret, qrCodeService.generateQrCodeDataUri(otpAuthUri));
    }

    @Transactional
    public void enableMfa(Long userId, String code) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));
        if (user.getMfaSecret() == null) {
            throw new BadRequestException("Start MFA setup before enabling it");
        }
        if (!totpService.verifyCode(user.getMfaSecret(), code)) {
            throw new BadRequestException("Invalid authentication code");
        }
        user.setMfaEnabled(true);
        userRepository.save(user);
    }

    @Transactional
    public void disableMfa(Long userId, String code) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));
        if (!user.isMfaEnabled() || user.getMfaSecret() == null) {
            throw new BadRequestException("MFA is not currently enabled");
        }
        if (!totpService.verifyCode(user.getMfaSecret(), code)) {
            throw new BadRequestException("Invalid authentication code");
        }
        user.setMfaEnabled(false);
        user.setMfaSecret(null);
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public LoginResponse.UserSummary getCurrentUserSummary(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));
        Long employeeId = employeeRepository.findByUserId(user.getId()).map(Employee::getId).orElse(null);
        String fullName = employeeRepository.findByUserId(user.getId())
                .map(e -> e.getFirstName() + " " + e.getLastName())
                .orElse(user.getUsername());
        return new LoginResponse.UserSummary(
                user.getId(), user.getUsername(), user.getEmail(), user.getRole().name(), employeeId, fullName, user.isMfaEnabled());
    }

    private AuthResult issueTokens(User user) {
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getUsername(), user.getRole().name());

        String rawRefreshToken = jwtService.generateRawRefreshToken();
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(jwtService.hashRefreshToken(rawRefreshToken));
        refreshToken.setExpiresAt(Instant.now().plusMillis(jwtService.getRefreshTokenExpirationMs()));
        refreshTokenRepository.save(refreshToken);

        Long employeeId = employeeRepository.findByUserId(user.getId()).map(Employee::getId).orElse(null);
        String fullName = employeeRepository.findByUserId(user.getId())
                .map(e -> e.getFirstName() + " " + e.getLastName())
                .orElse(user.getUsername());

        LoginResponse.UserSummary summary = new LoginResponse.UserSummary(
                user.getId(), user.getUsername(), user.getEmail(), user.getRole().name(), employeeId, fullName, user.isMfaEnabled());

        LoginResponse response = new LoginResponse(
                accessToken, "Bearer", jwtService.getAccessTokenExpirationMs(), summary);

        return AuthResult.tokens(response, rawRefreshToken);
    }
}
