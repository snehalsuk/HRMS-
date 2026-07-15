package com.hrms.dto.auth;

public record LoginInitiationResponse(
        boolean mfaRequired,
        String mfaToken,
        LoginResponse tokens
) {
    public static LoginInitiationResponse withTokens(LoginResponse tokens) {
        return new LoginInitiationResponse(false, null, tokens);
    }

    public static LoginInitiationResponse mfaChallenge(String mfaToken) {
        return new LoginInitiationResponse(true, mfaToken, null);
    }
}
