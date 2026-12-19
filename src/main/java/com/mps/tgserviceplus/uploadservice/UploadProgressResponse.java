package com.mps.tgserviceplus.uploadservice;

import com.fasterxml.jackson.annotation.JsonProperty;

public record UploadProgressResponse (
    String status,
    Integer percent,
    @JsonProperty("message_id")
    Long messageId,
    @JsonProperty("file_name")
    String fileName,
    String error
){}
