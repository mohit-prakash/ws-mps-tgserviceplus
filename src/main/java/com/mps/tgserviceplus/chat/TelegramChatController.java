package com.mps.tgserviceplus.chat;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tgserviceplus")
@RequiredArgsConstructor
class TelegramChatController {

    private final TelegramChatService service;
/**
     * Creates a new Telegram chat record in the system.
     *
     * @param request the payload containing chat details
     * @return the saved TelegramChatEntity with HTTP 201 Created status
     */
    @PostMapping("/createchat")
    public ResponseEntity<TelegramChatEntity> createChat(
            @RequestBody TelegramChatRequest request) {

        TelegramChatEntity saved = service.createChat(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}