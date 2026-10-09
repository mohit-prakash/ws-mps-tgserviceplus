package com.mps.tgserviceplus.botservice;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tgserviceplus")
@RequiredArgsConstructor
public class BotController {

    private final BotService botService;

    @PostMapping("/registerBot")
    public ResponseEntity<?> registerBot(
            @RequestBody RegisterBotRequest request) {

        TelegramBotEntity bot = botService.registerBot(request.getBotToken());
        return ResponseEntity.ok(bot);
    }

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