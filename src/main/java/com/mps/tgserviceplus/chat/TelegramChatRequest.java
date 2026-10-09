package com.mps.tgserviceplus.chat;

import lombok.Data;

@Data
class TelegramChatRequest {
    //Group name or Channel name
    private String chatName;
    //-100xxxx
    private Long chatId;
    //Private Group or Channel
    private String chatType;
    private String username="NA";
}