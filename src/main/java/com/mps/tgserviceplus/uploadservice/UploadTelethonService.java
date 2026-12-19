package com.mps.tgserviceplus.uploadservice;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
@RequiredArgsConstructor
public class UploadTelethonService {
    private final WebClient webClient;

    @Value("${telethon.base-url}")
    private String telethonBaseUrl;

    private final UploadServiceHelper uploadServiceHelper;

    public Mono<UploadResponse> uploadViaTelethon(UploadRequest uploadRequest) {
        return Mono.fromCallable(() -> uploadServiceHelper.getChatIdByChatName(uploadRequest.getChatName()))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(chatId-> {
                    MultipartBodyBuilder builder = new MultipartBodyBuilder();

                    builder.part("chat_id", chatId);
                    builder.part("file", uploadRequest.getFile())
                            .filename(uploadRequest.getFile().filename())
                            .contentType(MediaType.APPLICATION_OCTET_STREAM);

                    if (uploadRequest.getCaption() != null) {
                        builder.part("caption", uploadRequest.getCaption());
                    }
                    return webClient.post()
                            .uri(telethonBaseUrl + "/api/upload")
                            .contentType(MediaType.MULTIPART_FORM_DATA)
                            .body(BodyInserters.fromMultipartData(builder.build()))
                            .retrieve()
                            .bodyToMono(UploadResponse.class);
                });
    }

    public Mono<UploadProgressResponse> getUploadProgress(String uploadId) {
        return webClient.get()
                .uri(telethonBaseUrl + "/api/upload_progress?upload_id={uploadId}", uploadId)
                .retrieve()
                .bodyToMono(UploadProgressResponse.class);
    }
}
