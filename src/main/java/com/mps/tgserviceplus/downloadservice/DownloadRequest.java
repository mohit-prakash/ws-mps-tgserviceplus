package com.mps.tgserviceplus.downloadservice;

public record DownloadRequest(
        String chatName,
        Long messageId
) {}