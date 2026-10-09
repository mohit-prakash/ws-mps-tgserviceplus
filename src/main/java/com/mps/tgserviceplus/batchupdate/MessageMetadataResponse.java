package com.mps.tgserviceplus.batchupdate;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
class MessageMetadataResponse {

    @JsonProperty("chat_id")
    private Long chatId;

    private Integer count;

    private List<MessageMetadata> messages;

    // getters & setters
}