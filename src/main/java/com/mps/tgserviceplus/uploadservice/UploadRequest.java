package com.mps.tgserviceplus.uploadservice;

import com.mps.tgserviceplus.telegramapi.TelegramMediaType;
import lombok.Data;
import org.springframework.http.codec.multipart.FilePart;

@Data
public class UploadRequest {
    private String chatName;
    private String caption;
    private FilePart file;
    private TelegramMediaType telegramMediaType = TelegramMediaType.DOCUMENT;
}
