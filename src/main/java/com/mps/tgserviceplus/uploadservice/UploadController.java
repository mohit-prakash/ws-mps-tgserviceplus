package com.mps.tgserviceplus.uploadservice;

import com.mps.tgserviceplus.telegramapi.TelegramMediaType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UploadController {

    private final UploadService uploadService;

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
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
}