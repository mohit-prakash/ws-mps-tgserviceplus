package com.mps.tgserviceplus.telegramapi;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class TelegramMessage {

    @JsonProperty("message_id")
    private Long messageId;

    @JsonProperty("sender_chat")
    private TelegramChat senderChat;

    private TelegramChat chat;

    /**
     * Telegram sends UNIX epoch seconds
     */
    private Long date;

    // Media (only ONE of these will be non-null)
    private TelegramDocument document;
    private TelegramVideo video;
    private TelegramAudio audio;
    private List<TelegramPhoto> photo;
    private String caption;
}
