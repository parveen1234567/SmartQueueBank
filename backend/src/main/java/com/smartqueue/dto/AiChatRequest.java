
package com.smartqueue.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AiChatRequest(
        @NotBlank(message = "Please enter a message.")
        @Size(max = 2000, message = "Message cannot exceed 2000 characters")
        String message
) {
}
