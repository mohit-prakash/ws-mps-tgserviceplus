package com.mps.tgserviceplus.botservice;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "Telegram Bot Controller",
        description = "Link bot to chat or register bot in DB"
)
@RestController
@RequestMapping("/api/tgserviceplus")
@RequiredArgsConstructor
public class BotController {

    private final BotService botService;

    @Operation(
            summary = "Register a new Telegram chat",
            description = "Registers a new Telegram chat in the system. It uses telegram api to validate bot"
    )
    @PostMapping("/registerBot")
    public ResponseEntity<?> registerBot(
            @RequestBody RegisterBotRequest request) {

        TelegramBotEntity bot = botService.registerBot(request.getBotToken());
        return ResponseEntity.ok(bot);
    }

    @Operation(
            summary = "Link bot to chat",
            description = "Links a registered bot to a specific Telegram chat."
    )
    @PostMapping("/linkBotToChat")
    public ResponseEntity<String> linkBotToChat(
            @RequestParam String chatName,
            @RequestParam String botName,
            @RequestParam(defaultValue = "false") boolean makeDefault
    ) {
        botService.linkBotToChat(chatName, botName, makeDefault);
        return ResponseEntity.ok("Bot linked to chat successfully.");
    }
}