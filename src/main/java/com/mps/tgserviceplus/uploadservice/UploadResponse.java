package com.mps.tgserviceplus.uploadservice;

import lombok.Data;

@Data
public class UploadResponse {
    private String status;
    private String upload_id;
    private String file_name;
    private String messageId;
}
