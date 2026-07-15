package com.hrms.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record MfaCodeRequest(
        @NotBlank(message = "Code is required") String code
) {
}
