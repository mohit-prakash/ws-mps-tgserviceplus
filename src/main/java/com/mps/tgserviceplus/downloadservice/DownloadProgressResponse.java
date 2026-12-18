package com.mps.tgserviceplus.downloadservice;

import com.fasterxml.jackson.annotation.JsonProperty;

public record DownloadProgressResponse(
        String status,
        Integer percent,

        @JsonProperty("file_name")
        String fileName
) {}