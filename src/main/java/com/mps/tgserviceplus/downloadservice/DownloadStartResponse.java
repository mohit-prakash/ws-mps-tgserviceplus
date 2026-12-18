package com.mps.tgserviceplus.downloadservice;

import com.fasterxml.jackson.annotation.JsonProperty;

public record DownloadStartResponse(
        String status,

        @JsonProperty("download_id")
        String downloadId
) {}