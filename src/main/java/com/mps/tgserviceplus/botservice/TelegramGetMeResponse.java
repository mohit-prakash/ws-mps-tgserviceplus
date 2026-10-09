package com.mps.tgserviceplus.botservice;

import lombok.Data;

@Data
public class TelegramGetMeResponse {
    private boolean ok;
    private Result result;

    @Data
    public static class Result {
        private Long id;
        private boolean is_bot;
        private String first_name;
        private String username;
        private Boolean can_join_groups;
        private Boolean can_read_all_group_messages;
        private Boolean supports_inline_queries;
    }
}