package com.mps.tgserviceplus.batchupdate;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tgserviceplus")
public class BatchUpdateController {

    private final BatchUpdateService batchUpdateService;

    @PostMapping("/batchupdate")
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