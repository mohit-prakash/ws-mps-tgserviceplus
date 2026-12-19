package com.mps.tgserviceplus.uploadservice;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Slf4j
@Service
@RequiredArgsConstructor
public class UploadService {

    private final UploadServiceHelper uploadServiceHelper;
    private final UploadTelethonService uploadTelethonService;

    public Mono<UploadResponse> uploadService(UploadRequest uploadRequest) {
        return uploadServiceHelper.getFileSizeInMb(uploadRequest.getFile())
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(fileSizeInMb -> {
                    if (fileSizeInMb > 50 || uploadRequest.getTelegramMediaType()== null) {
                        log.info("File size is greater than 50MB, using Telethon for upload");
                        return uploadViaTelethonService(uploadRequest);
                    } else {
                        log.info("File size is less than or equal to 50MB, using Telegram API for upload");
                        return uploadViaTelegramApiService(uploadRequest);
                    }
                });
    }

    private Mono<UploadResponse> uploadViaTelegramApiService(UploadRequest request) {

        return uploadServiceHelper.uploadViaTelegramApi(request)
                .flatMap(response ->
                        Mono.fromRunnable(() -> uploadServiceHelper.saveTelegramResponse(response))
                                .subscribeOn(Schedulers.boundedElastic()) // offload to boundedElastic
                                .thenReturn(response) // pass response downstream
                ).map(response -> {
                    UploadResponse uploadResponse = new UploadResponse();
                    uploadResponse.setStatus(response.isOk()?"Completed":"Failed");
                    uploadResponse.setMessageId(response.getResult()!=null?response.getResult().getMessageId().toString():"");
                    return uploadResponse;
                } )
                .onErrorResume(ex -> {
                    log.warn("Telegram API failed, switching to TgService: {}", ex.getMessage());
                    return uploadTelethonService.uploadViaTelethon(request);
                });
    }

    private Mono<UploadResponse> uploadViaTelethonService(UploadRequest uploadRequest) {
        return uploadTelethonService.uploadViaTelethon(uploadRequest);
    }

}
