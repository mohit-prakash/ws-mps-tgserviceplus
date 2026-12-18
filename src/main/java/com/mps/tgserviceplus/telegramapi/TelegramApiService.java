package com.mps.tgserviceplus.telegramapi;

import com.mps.tgserviceplus.util.CryptoUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelegramApiService {
    private final WebClient webClient;
    private final CryptoUtil cryptoUtil;

    public Mono<TelegramApiResponse<TelegramMessage>> sendMedia(TelegramApiRequest request) {

        if (request.getChatId() == null) {
            return Mono.error(new IllegalArgumentException("chatId is required"));
        }

        if (request.getMediaType() == null) {
            return Mono.error(new IllegalArgumentException("mediaType is required"));
        }

        if (request.getFilePart() == null && request.getFileIdOrUrl() == null) {
            return Mono.error(new IllegalArgumentException(
                    "Either file or fileIdOrUrl must be provided"
            ));
        }

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("chat_id", request.getChatId());

        if (request.getCaption() != null) {
            body.add("caption", request.getCaption());
        }

        TelegramMediaType type = request.getMediaType();
        if (request.getFilePart()!=null) {
            body.add(request.getMediaType().getMultipartKey(), request.getFilePart());
        } else if (request.getFileIdOrUrl() != null) {
            body.add(request.getMediaType().getMultipartKey(), request.getFileIdOrUrl());
        }

        return webClient.post()
                .uri(baseUrl(request.getEncryptedBotToken()) + type.getApiMethod())
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(body))
                .exchangeToMono(response -> {

                    // ✅ SUCCESS
                    if (response.statusCode().is2xxSuccessful()) {
                        return response.bodyToMono(
                                new ParameterizedTypeReference<>() {}
                        );
                    }

                    // ❌ ERROR (Telegram response captured here)
                    return response.bodyToMono(TelegramApiErrorResponse.class)
                            .doOnNext(errorBody -> {
                                log.error("Telegram API failed. HTTP Status : {} and Response: {}", response.statusCode(), errorBody.getDescription());
                            })
                            .flatMap(errorBody ->
                                    Mono.error(new TelegramApiException(
                                            response.statusCode(),
                                            errorBody
                                    ))
                            );
                });
    }

    //May be used for sending text messages in future
    public Mono<TelegramApiResponse<TelegramMessage>> sendMessage(TelegramApiRequest request) {
        if (request.getChatId() == null || request.getText() == null) {
            return Mono.error(new IllegalArgumentException("chatId and text are required"));
        }
        return webClient.get()
                .uri(baseUrl(request.getEncryptedBotToken())+"sendMessage?chat_id="+request.getChatId()+"&text="+request.getText())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<>() {});
    }


    private String baseUrl(String encryptedBotToken) {
        String botToken = cryptoUtil.decrypt(encryptedBotToken);
        return "https://api.telegram.org/bot" + botToken + "/";
    }
}