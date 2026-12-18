package com.mps.tgserviceplus.chat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
class TelegramChatRequest {
    //Group name or Channel name
    @Schema(
            description = "Name of the Telegram channel or group. No need to put actual name. You can put any friendly name. Server resolves this name into a Telegram chat ID.",
            example = "MyTelegramChannel",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String chatName;
    //-100xxxx
    @Schema(
            description = "Unique identifier for the Telegram channel or group. This is usually a numeric ID that starts with -100.",
            example = "-1001234567890",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Long chatId;
    //Private Group or Channel
    @Schema(
            description = "Indicates whether the Telegram channel or group is private/public.",
            example = "Private Group/Channel or Public Group/Channel",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED
    )
    private String chatType;
    @Schema(
            description = "Username of  Telegram chat. This is usually the @username of the channel or group.",
            example = "@mytelegramchannel",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED
    )
    private String username="NA";
}