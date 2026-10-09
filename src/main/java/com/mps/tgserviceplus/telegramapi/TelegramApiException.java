package com.mps.tgserviceplus.telegramapi;

import lombok.Getter;
import org.springframework.http.HttpStatusCode;

@Getter
public class TelegramApiException extends RuntimeException {

    private final HttpStatusCode statusCode;
    private final TelegramApiErrorResponse responseBody;

    public TelegramApiException(HttpStatusCode statusCode, TelegramApiErrorResponse responseBody) {
        super("Telegram API error: " + statusCode);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

}