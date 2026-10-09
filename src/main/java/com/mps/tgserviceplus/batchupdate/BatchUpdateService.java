package com.mps.tgserviceplus.batchupdate;

import com.mps.tgserviceplus.chat.TelegramChatEntity;
import com.mps.tgserviceplus.chat.TelegramChatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class BatchUpdateService {

    private final TelegramMessageRepository messageRepository;
    private final TelegramMediaRepository mediaRepository;
    private final TelegramChatRepository chatRepository;
    private final RestTemplate restTemplate;

    @Value("${telethon.base-url}")
    private String telethonBaseUrl;

    @Transactional
    public BatchUpdateResponse syncChat(String chatName, boolean shouldSkipLatestMessageId) {

        Long chatId = getChatIdByChatName(chatName);

        // 1️⃣ Get last message_id from DB
        Optional<TelegramMessageEntity> lastMessageOpt =
                messageRepository.findTopByChatIdOrderByMessageIdDesc(chatId);

        Long afterMessageId = lastMessageOpt
                .map(TelegramMessageEntity::getMessageId)
                .orElse(null);

        // 2️⃣ Build URL
        String url = telethonBaseUrl + "/api/get_all_message_metadata?chat_id=" + chatId;

        if (afterMessageId != null) {
            url += "&after_message_id=" + afterMessageId;
        }

        log.info("Calling tgservice API: {}", url);

        MessageMetadataResponse response = null;
        try {
            response = restTemplate.getForObject(url, MessageMetadataResponse.class);
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            log.error("Error calling tgservice API: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Failed to fetch messages from tgservice API: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error calling tgservice API", e);
            throw new RuntimeException("Unexpected error calling tgservice API: " + e.getMessage());
        }

        if (response == null || response.getMessages() == null || response.getMessages().isEmpty()) {
            log.info("No new messages found for chat {}", chatId);
            return null;
        } else {
            log.info("Received {} messages from tgservice API for chatId {}",
                    response.getCount(), chatId);
        }
        int numberOfSavedRows = 0;
        BatchUpdateResponse batchUpdateResponse = new BatchUpdateResponse();
        batchUpdateResponse.setChatName(chatName);
        // 3️⃣ Insert messages + media
        for (MessageMetadata meta : response.getMessages()) {

            if (shouldSkipLatestMessageId && (Objects.equals(meta.getMessageId(), response.getMessages().get(0).getMessageId()))) {
                continue;
            }
            try {
                // 3.1 Create message
                TelegramMessageEntity message = createMessage(meta);
                messageRepository.save(message);
                // 3.2 Create media
                TelegramMediaEntity media = createMedia(meta, message);
                mediaRepository.save(media);
                batchUpdateResponse.getMessageIdAndStatus().put(meta.getMessageId(), "Success");
                numberOfSavedRows++;
            } catch (DataIntegrityViolationException e) {
                log.error("Duplicate message_id {} for chat_id {}: {}",
                        meta.getMessageId(), chatId, e.getMessage());
            } catch (Exception e) {
                log.error("Failed to insert message_id {} for chat_id {}: {}",
                        meta.getMessageId(), chatId, e.getMessage());
                batchUpdateResponse.getMessageIdAndStatus().put(meta.getMessageId(), "Fail");
                continue;
            }

        }
        log.info("Inserted {} messages for chat {}", numberOfSavedRows, chatId);
        return batchUpdateResponse;
    }

    private Long getChatIdByChatName(String chatName) {

        TelegramChatEntity chat = chatRepository.findByChatName(chatName)
                .orElseThrow(() ->
                        new IllegalArgumentException("Chat not found for chat_name: " + chatName));

        return chat.getChatId();
    }

    private TelegramMessageEntity createMessage(MessageMetadata meta) {
        TelegramMessageEntity message = new TelegramMessageEntity();
        message.setChatId(meta.getChatId());
        message.setMessageId(meta.getMessageId());
        message.setMessageType(meta.getMessageType());
        message.setCaption(meta.getCaption());
        message.setMessageDate(meta.getMessageDate().toLocalDateTime());
        message.setCreatedBy("ws_mps_tgserviceplus");
        message.setUpdatedBy("ws_mps_tgserviceplus");
        return message;
    }

    private TelegramMediaEntity createMedia(MessageMetadata meta, TelegramMessageEntity message) {
        TelegramMediaEntity media = new TelegramMediaEntity();
        media.setMessage(message);
        media.setFileName(meta.getFileName());
        media.setMimeType(meta.getMimeType());
        media.setFileSize(meta.getFileSize());
        media.setMediaType(meta.getMediaType());
        media.setDuration(meta.getDuration());
        media.setWidth(meta.getWidth());
        media.setHeight(meta.getHeight());
        media.setCreatedBy("ws_mps_tgserviceplus");
        media.setUpdatedBy("ws_mps_tgserviceplus");
        media.setUpdatedAt(LocalDateTime.now().atZone(ZoneId.of("Asia/Kolkata")).toLocalDateTime());
        return  media;
    }
}
