package com.mps.tgserviceplus.downloadservice;

import java.util.List;

import com.mps.tgserviceplus.uploadservice.UploadServiceHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Tag(
        name = "Media Downloads",
        description = "Download, track and stream Telegram media"
)
@RestController
@RequestMapping("/api/downloads")
@RequiredArgsConstructor
public class DownloadController {

    private static final Logger log = LoggerFactory.getLogger(DownloadController.class);
    private final WebClient webClient;
    private final UploadServiceHelper uploadServiceHelper;

    @Value("${telethon.base-url}")
    private String telethonBaseUrl;

    @Operation(
            summary = "Start media download",
            description = "Starts downloading Telegram media using chat name and message ID."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Download started successfully",
            content = @Content(
                    schema = @Schema(implementation = DownloadStartResponse.class)
            )
    )
    @PostMapping
    public Mono<DownloadStartResponse> startDownload(
            @RequestBody DownloadRequest request
    ) {
        Long chatId = uploadServiceHelper.getChatIdByChatName(
                request.chatName()
        );

        return webClient.post()
                .uri(telethonBaseUrl + "/api/download")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(
                        BodyInserters.fromMultipartData("chat_id", chatId.toString())
                                .with("message_id", request.messageId().toString())
                )
                .retrieve()
                .onStatus(
                        status -> status.isError(),
                        response -> response.bodyToMono(String.class)
                                .defaultIfEmpty("No error details returned")
                                .flatMap(errorBody ->
                                        Mono.error(new RuntimeException(
                                                "Telethon API error: "
                                                        + response.statusCode()
                                                        + " - " + errorBody
                                        ))
                                )
                )
                .bodyToMono(DownloadStartResponse.class);
    }

    @Operation(
            summary = "Get download progress",
            description = "Returns the current download status and percentage."
    )
    @GetMapping("/{downloadId}/progress")
    public Mono<DownloadProgressResponse> getDownloadProgress(
            @PathVariable String downloadId
    ) {
        return webClient.get()
                .uri(
                        telethonBaseUrl
                                + "/api/download_progress?download_id={downloadId}",
                        downloadId
                )
                .retrieve()
                .bodyToMono(DownloadProgressResponse.class);
    }

    @Operation(
            summary = "Download or stream media",
            description = "Returns the completed media file. "
                    + "Use download mode for downloading and stream mode for video playback."
    )
    @GetMapping("/media/{downloadId}")
    public Mono<ResponseEntity<Flux<DataBuffer>>> getMedia(
            @PathVariable String downloadId,
            @RequestParam(defaultValue = "download") String mode,
            ServerWebExchange exchange
    ) {
        if (!List.of("download", "stream").contains(mode)) {
            return Mono.just(ResponseEntity.badRequest().build());
        }

        return webClient.get()
                .uri(telethonBaseUrl
                                + "/api/media?download_id={id}&mode={mode}",
                        downloadId, mode)
                .headers(headers -> {
                    // Forward Range header for video seeking
                    String range = exchange.getRequest()
                            .getHeaders()
                            .getFirst(HttpHeaders.RANGE);

                    if (range != null) {
                        headers.set(HttpHeaders.RANGE, range);
                    }
                })
                .retrieve()
                .toEntityFlux(DataBuffer.class)
                .map(upstream -> {
                    HttpHeaders headers = new HttpHeaders();

                    copyHeader(upstream.getHeaders(), headers,
                            HttpHeaders.CONTENT_TYPE);
                    copyHeader(upstream.getHeaders(), headers,
                            HttpHeaders.CONTENT_LENGTH);
                    copyHeader(upstream.getHeaders(), headers,
                            HttpHeaders.CONTENT_RANGE);
                    copyHeader(upstream.getHeaders(), headers,
                            HttpHeaders.ACCEPT_RANGES);
                    copyHeader(upstream.getHeaders(), headers,
                            HttpHeaders.CONTENT_DISPOSITION);

                    return ResponseEntity
                            .status(upstream.getStatusCode())
                            .headers(headers)
                            .body(upstream.getBody());
                });
    }

    private void copyHeader(
            HttpHeaders source,
            HttpHeaders target,
            String headerName
    ) {
        List<String> values = source.get(headerName);

        if (values != null) {
            target.put(headerName, values);
        }
    }

}
