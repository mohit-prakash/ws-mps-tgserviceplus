package com.mps.tgserviceplus.batchupdate;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.OffsetDateTime;

@Data
class MessageMetadata {

    @JsonProperty("chat_id")
    private Long chatId;

    @JsonProperty("message_id")
    private Long messageId;

    @JsonProperty("message_type")
    private String messageType;

    private String caption;

    @JsonProperty("message_date")
    private OffsetDateTime messageDate;

    @JsonProperty("file_name")
    private String fileName;

    @JsonProperty("mime_type")
    private String mimeType;

    @JsonProperty("file_size")
    private Long fileSize;

    @JsonProperty("media_type")
    private String mediaType;

    private Integer duration;
    private Integer width;
    private Integer height;

}