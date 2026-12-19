package com.mps.tgserviceplus.uploadservice;

import com.mps.tgserviceplus.telegramapi.TelegramMediaType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@Tag(
        name = "Upload Controller",
        description = "Upload media to Telegram chats using chat name and caption"
)
@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class UploadController {

    private final UploadService uploadService;
    private final UploadTelethonService uploadTelethonService;

    @Operation(
            summary = "Upload media to Telegram",
            description = "Uploads media to Telegram chats using chat name, caption and sendAs (document, photo, video, audio)."
    )
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<ResponseEntity<UploadResponse>> upload(

            @RequestParam("chatName") String chatName,
            @RequestParam(value = "caption", required = false) String caption,
            @RequestParam(value = "sendAs", required = false) String sendAs,
            @RequestPart("file") FilePart file
    ) {
        UploadRequest request = new UploadRequest();
        request.setChatName(chatName);
        request.setCaption(caption);
        request.setFile(file);
        if (StringUtils.hasText(sendAs)) {
            request.setTelegramMediaType(TelegramMediaType.valueOf(sendAs.toUpperCase()));
        }

        return uploadService.uploadService(request)
                .map(ResponseEntity::ok)
                .onErrorResume(ex ->
                        Mono.just(
                                ResponseEntity
                                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                        .build()
                        )
                );
    }

    @Operation(
            summary = "Upload progress",
            description = "Get the progress of an ongoing upload using the upload ID."
    )
    @GetMapping("/progress/{uploadId}")
    public Mono<ResponseEntity<UploadProgressResponse>> getUploadProgress(
            @PathVariable String uploadId
    ) {
        return uploadTelethonService.getUploadProgress(uploadId)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
}