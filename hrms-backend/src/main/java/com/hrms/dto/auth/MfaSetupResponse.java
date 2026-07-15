package com.hrms.dto.auth;

public record MfaSetupResponse(
        String secret,
        String qrCodeDataUri
) {
}
