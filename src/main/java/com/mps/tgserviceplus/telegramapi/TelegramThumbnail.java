package com.mps.tgserviceplus.telegramapi;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class TelegramThumbnail {

    @JsonProperty("file_id")
    private String fileId;

    @JsonProperty("file_unique_id")
    private String fileUniqueId;

    private Integer width;
    private Integer height;

    @JsonProperty("file_size")
    private Long fileSize;
}