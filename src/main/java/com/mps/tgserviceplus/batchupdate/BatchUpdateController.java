package com.mps.tgserviceplus.batchupdate;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "Batch Update Controller",
        description = "Sync Telegram chat messages with the database"
)
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tgserviceplus")
public class BatchUpdateController {

    private final BatchUpdateService batchUpdateService;

    @Operation(
            summary = "Batch Update Chat Messages",
            description = "Syncs Telegram chat messages with the database for a given chat name."
    )
    @PostMapping("/batchUpdate")
    public ResponseEntity<?> updateChat(@RequestBody BatchUpdateRequest request) {
        try {
            BatchUpdateResponse batchUpdateResponse = batchUpdateService.syncChat(request.getChatName(), false);
            if (batchUpdateResponse == null) {
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(batchUpdateResponse);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }
}