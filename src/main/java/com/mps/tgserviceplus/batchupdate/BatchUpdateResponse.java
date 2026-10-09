package com.mps.tgserviceplus.batchupdate;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
class BatchUpdateResponse {
    private String chatName;
    private Map<Long, String> messageIdAndStatus = new HashMap<>();
}
