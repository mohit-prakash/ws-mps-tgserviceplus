package com.mps.tgserviceplus.telegramapi;

import lombok.Data;
import org.springframework.http.codec.multipart.FilePart;

@Data
public class TelegramApiRequest {
    private Long chatId;
    private String caption;
    private FilePart filePart;
    // Or use existing Telegram file_id or URL
    private String fileIdOrUrl;
    // Optional: for video/audio streaming
    private Boolean supportsStreaming=true;
    private TelegramMediaType mediaType;
    //used for sendMessage
    private String text;
    private String encryptedBotToken;
}