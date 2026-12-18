package com.mps.tgserviceplus.chat;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "Telegram Chat Controller",
        description = "Save chat name and chat ID to the database"
)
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

    @Operation(
            summary = "Register a new Telegram chat",
            description = "Registers a new Telegram chat in the system."
    )
    @PostMapping("/registerChannelOrGroup")
    public ResponseEntity<TelegramChatEntity> registerChannelOrGroup(
            @RequestBody TelegramChatRequest request) {

        TelegramChatEntity saved = service.createChat(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}