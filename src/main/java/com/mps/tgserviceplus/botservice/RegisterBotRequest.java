package com.mps.tgserviceplus.botservice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class RegisterBotRequest {
    @Schema(
            description = "Telegram bot token.",
            example = "123456789:ABCdefGhIJKlmNoPQRsTUVwxyZ",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String botToken;
}