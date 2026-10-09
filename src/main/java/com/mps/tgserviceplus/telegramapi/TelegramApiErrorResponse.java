package com.mps.tgserviceplus.telegramapi;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TelegramApiErrorResponse {
    private String ok;
    private String error_code;
    private String description;
}
