package com.hrms.dto.auth;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresInMs,
        UserSummary user
) {
    public record UserSummary(
            Long id,
            String username,
            String email,
            String role,
            Long employeeId,
            String fullName,
            boolean mfaEnabled
    ) {
    }
}
