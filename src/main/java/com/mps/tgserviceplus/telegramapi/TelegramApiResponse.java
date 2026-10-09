package com.mps.tgserviceplus.telegramapi;

import lombok.Data;

@Data
public class TelegramApiResponse<T> {
    private boolean ok;
    private T result;
}