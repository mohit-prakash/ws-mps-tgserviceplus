package com.mps.tgserviceplus.telegramapi;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class TelegramVideo {

    private Integer duration;
    private Integer width;
    private Integer height;

    @JsonProperty("file_name")
    private String fileName;

    @JsonProperty("mime_type")
    private String mimeType;

    @JsonProperty("file_id")
    private String fileId;

    @JsonProperty("file_unique_id")
    private String fileUniqueId;

    @JsonProperty("file_size")
    private Long fileSize;

    private TelegramThumbnail thumbnail;
    private TelegramThumbnail thumb;
}