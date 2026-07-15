package com.hrms.controller;

import com.hrms.dto.auth.LoginInitiationResponse;
import com.hrms.dto.auth.LoginRequest;
import com.hrms.dto.auth.LoginResponse;
import com.hrms.dto.auth.MfaCodeRequest;
import com.hrms.dto.auth.MfaLoginVerifyRequest;
import com.hrms.dto.auth.MfaSetupResponse;
import com.hrms.dto.common.ApiResponse;
import com.hrms.security.CustomUserDetails;
import com.hrms.security.JwtService;
import com.hrms.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginInitiationResponse>> login(
            @Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        AuthService.AuthResult result = authService.login(request);

        if (result.mfaRequired()) {
            return ResponseEntity.ok(ApiResponse.success(
                    "Multi-factor authentication code required", LoginInitiationResponse.mfaChallenge(result.mfaToken())));
        }

        attachRefreshCookie(response, result.rawRefreshToken());
        return ResponseEntity.ok(ApiResponse.success("Login successful", LoginInitiationResponse.withTokens(result.response())));
    }

    @PostMapping("/mfa/verify-login")
    public ResponseEntity<ApiResponse<LoginResponse>> verifyMfaLogin(
            @Valid @RequestBody MfaLoginVerifyRequest request, HttpServletResponse response) {
        AuthService.AuthResult result = authService.verifyMfaAndLogin(request.mfaToken(), request.code());
        attachRefreshCookie(response, result.rawRefreshToken());
        return ResponseEntity.ok(ApiResponse.success("Login successful", result.response()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refresh(
            HttpServletRequest request, HttpServletResponse response) {
        String rawRefreshToken = extractRefreshCookie(request);
        AuthService.AuthResult result = authService.refresh(rawRefreshToken);
        attachRefreshCookie(response, result.rawRefreshToken());
        return ResponseEntity.ok(ApiResponse.success("Token refreshed", result.response()));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletRequest request, HttpServletResponse response) {
        String rawRefreshToken = extractRefreshCookie(request);
        authService.logout(rawRefreshToken);
        clearRefreshCookie(response);
        return ResponseEntity.ok(ApiResponse.success("Logged out", null));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<LoginResponse.UserSummary>> me(Authentication authentication) {
        LoginResponse.UserSummary summary = authService.getCurrentUserSummary(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    @PostMapping("/mfa/setup")
    public ResponseEntity<ApiResponse<MfaSetupResponse>> setupMfa(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(ApiResponse.success(authService.setupMfa(principal.getId())));
    }

    @PostMapping("/mfa/enable")
    public ResponseEntity<ApiResponse<Void>> enableMfa(
            @AuthenticationPrincipal CustomUserDetails principal, @Valid @RequestBody MfaCodeRequest request) {
        authService.enableMfa(principal.getId(), request.code());
        return ResponseEntity.ok(ApiResponse.success("MFA enabled", null));
    }

    @PostMapping("/mfa/disable")
    public ResponseEntity<ApiResponse<Void>> disableMfa(
            @AuthenticationPrincipal CustomUserDetails principal, @Valid @RequestBody MfaCodeRequest request) {
        authService.disableMfa(principal.getId(), request.code());
        return ResponseEntity.ok(ApiResponse.success("MFA disabled", null));
    }

    private void attachRefreshCookie(HttpServletResponse response, String rawRefreshToken) {
        ResponseCookie cookie = ResponseCookie.from(jwtService.getRefreshCookieName(), rawRefreshToken)
                .httpOnly(true)
                .secure(jwtService.isCookieSecure())
                .sameSite("Strict")
                .path("/api/auth")
                .maxAge(jwtService.getRefreshTokenExpirationMs() / 1000)
                .build();
        response.addHeader("Set-Cookie", cookie.toString());
    }

    private void clearRefreshCookie(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(jwtService.getRefreshCookieName(), "")
                .httpOnly(true)
                .secure(jwtService.isCookieSecure())
                .sameSite("Strict")
                .path("/api/auth")
                .maxAge(0)
                .build();
        response.addHeader("Set-Cookie", cookie.toString());
    }

    private String extractRefreshCookie(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return null;
        }
        for (Cookie cookie : request.getCookies()) {
            if (jwtService.getRefreshCookieName().equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
