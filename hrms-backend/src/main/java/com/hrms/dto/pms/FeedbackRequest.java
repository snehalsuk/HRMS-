package com.hrms.dto.pms;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record FeedbackRequest(
        @NotNull(message = "Recipient is required") Long toEmployeeId,
        @NotBlank(message = "Type is required") String type, // PEER, MANAGER_1ON1
        @NotBlank(message = "Message is required") String message
) {
}
