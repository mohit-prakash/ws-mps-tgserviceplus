package com.mps.tgserviceplus.uploadservice;

import com.mps.tgserviceplus.batchupdate.*;
import com.mps.tgserviceplus.botservice.TelegramChatBotRepository;
import com.mps.tgserviceplus.chat.TelegramChatEntity;
import com.mps.tgserviceplus.chat.TelegramChatRepository;
import com.mps.tgserviceplus.telegramapi.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class UploadServiceHelper {
    private final TelegramApiService telegramApiService;
    private final BatchUpdateService batchUpdateService;
    private final TelegramMessageRepository messageRepository;
    private final TelegramChatBotRepository chatBotRepository;
    private final TelegramMediaRepository mediaRepository;
    private final TelegramChatRepository chatRepository;

    public Long getChatIdByChatName(String chatName) {
        return chatRepository.findByChatName(chatName)
                .map(TelegramChatEntity::getChatId)
                .orElseThrow(() -> new IllegalArgumentException("Chat not found: " + chatName));
    }

    @Transactional
    public void saveTelegramResponse(TelegramApiResponse<TelegramMessage> telegramResponse) {
        if (telegramResponse.isOk()) {
            Long latestMessageIdInTable = messageRepository.findLatestIdByChatId(telegramResponse.getResult().getChat().getId()).orElse(null);
            if (latestMessageIdInTable != null && latestMessageIdInTable + 1 == telegramResponse.getResult().getMessageId()) {
                saveTelegramMessageAndMediaDetails(telegramResponse);
            } else {
                batchUpdateService.syncChat(telegramResponse.getResult().getChat().getTitle(), true);
                saveTelegramMessageAndMediaDetails(telegramResponse);
            }
        } else {
            log.info("Something wrong while uploading");
        }

    }

    private void saveTelegramMessageAndMediaDetails(TelegramApiResponse<TelegramMessage> telegramResponse) {
        TelegramMessageEntity messageEntity = createTelegramMessageEntity(telegramResponse);
        messageRepository.save(messageEntity);
        mediaRepository.save(createTelegramMediaEntity(telegramResponse, messageEntity));
    }

    private TelegramMediaEntity createTelegramMediaEntity(TelegramApiResponse<TelegramMessage> telegramResponse, TelegramMessageEntity messageEntity) {
        TelegramMessage result = telegramResponse.getResult();
        TelegramMediaEntity mediaEntity = new TelegramMediaEntity();

        TelegramMediaEntity extractedMedia = extractMediaDetails(result);

        mediaEntity.setMessage(messageEntity);
        mediaEntity.setCreatedBy("Telegram API");
        mediaEntity.setUpdatedBy("Telegram API");
        mediaEntity.setFileName(extractedMedia.getFileName());
        mediaEntity.setMimeType(extractedMedia.getMimeType());
        mediaEntity.setFileId(extractedMedia.getFileId());
        mediaEntity.setFileSize(extractedMedia.getFileSize());
        mediaEntity.setMediaType(getMessageType(extractedMedia.getMimeType()));
        mediaEntity.setFriendlyName(result.getCaption());
        mediaEntity.setFileUniqueId(extractedMedia.getFileUniqueId());
        return mediaEntity;
    }

    private TelegramMessageEntity createTelegramMessageEntity(TelegramApiResponse<TelegramMessage> telegramResponse) {
        TelegramMessageEntity messageEntity = new TelegramMessageEntity();
        TelegramMessage result = telegramResponse.getResult();

        TelegramMediaEntity extractedMedia = extractMediaDetails(result);

        messageEntity.setChatId(result.getChat().getId());
        messageEntity.setMessageId(result.getMessageId());
        messageEntity.setMessageType(getMessageType(extractedMedia.getMimeType()));
        messageEntity.setCaption(result.getCaption());
        messageEntity.setCreatedBy("Telegram API");
        messageEntity.setUpdatedBy("Telegram API");
        if (result.getDate() != null) {
            messageEntity.setMessageDate(java.time.LocalDateTime.ofInstant(java.time.Instant.ofEpochSecond(result.getDate()), java.time.ZoneId.systemDefault()));
        }
        messageEntity.setFetchedAt(java.time.LocalDateTime.now());
        return messageEntity;
    }

    private TelegramMediaEntity extractMediaDetails(TelegramMessage result) {
        TelegramMediaEntity info = new TelegramMediaEntity();
        if (result.getDocument() != null) {
            TelegramDocument doc = result.getDocument();
            info.setFileId(doc.getFileId());
            info.setFileUniqueId(doc.getFileUniqueId());
            info.setFileName(doc.getFileName());
            info.setMimeType(doc.getMimeType());
            info.setFileSize(doc.getFileSize());
        } else if (result.getVideo() != null) {
            TelegramVideo vid = result.getVideo();
            info.setFileId(vid.getFileId());
            info.setFileUniqueId(vid.getFileUniqueId());
            info.setFileName(vid.getFileName());
            info.setMimeType(vid.getMimeType());
            info.setFileSize(vid.getFileSize());
            info.setDuration(vid.getDuration());
            info.setWidth(vid.getWidth());
            info.setHeight(vid.getHeight());
        } else if (result.getAudio() != null) {
            TelegramAudio aud = result.getAudio();
            info.setFileId(aud.getFileId());
            info.setFileUniqueId(aud.getFileUniqueId());
            info.setFileName(aud.getFileName());
            info.setMimeType(aud.getMimeType());
            info.setFileSize(aud.getFileSize());
            info.setDuration(aud.getDuration());
        } else if (result.getPhoto() != null && !result.getPhoto().isEmpty()) {
            List<TelegramPhoto> photos = result.getPhoto();
            TelegramPhoto photo = photos.get(photos.size() - 1); // Get largest photo
            info.setFileId(photo.getFileId());
            info.setFileUniqueId(photo.getFileUniqueId());
            info.setFileName("photo_" + photo.getFileUniqueId() + ".jpg");
            info.setMimeType("image/jpeg");
            info.setFileSize(photo.getFileSize());
            info.setWidth(photo.getWidth());
            info.setHeight(photo.getHeight());
        }
        return info;
    }

    private String getMessageType(String mimeType) {
        if (StringUtils.hasText(mimeType)) {
            if (mimeType.startsWith("image")) {
                return "Photo";
            } else if (mimeType.startsWith("video")) {
                return "Video";
            } else if (mimeType.startsWith("audio")) {
                return "Audio";
            } else {
                return "File";
            }
        }
        return "";
    }

    public Mono<TelegramApiResponse<TelegramMessage>> uploadViaTelegramApi(UploadRequest request) {
        return Mono.fromCallable(()-> getChatIdByChatName(request.getChatName()))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(chatId -> telegramApiService.sendMedia(getTelegramApiRequest(request, chatId)));
    }

    private TelegramApiRequest getTelegramApiRequest(UploadRequest request, Long chatId) {
        String encryptedBotToken = getEncryptedBotTokenForDefaultBot(chatId);
        if (encryptedBotToken == null) {
            return new TelegramApiRequest();
        }
        TelegramApiRequest telegramApiRequest = new TelegramApiRequest();
        telegramApiRequest.setChatId(chatId);
        telegramApiRequest.setCaption(request.getCaption());
        telegramApiRequest.setMediaType(request.getTelegramMediaType());
        telegramApiRequest.setEncryptedBotToken(encryptedBotToken);
        telegramApiRequest.setFilePart(request.getFile());
        return telegramApiRequest;
    }

    private String getEncryptedBotTokenForDefaultBot(Long chatId) {
        return chatBotRepository.findDefaultBotToken(chatId).orElse(null);
    }

   public Mono<Long> getFileSizeInMb(FilePart file) {
       long headerSize = file.headers().getContentLength();

       if (headerSize > 0) {
           return Mono.just((long) Math.ceil((double) headerSize / (1024 * 1024)));
       }

       return file.content()
               .map(dataBuffer -> {
                   int size = dataBuffer.readableByteCount();
                   return (long) size;
               })
               .reduce(0L, Long::sum)
               .map(bytes -> (long) Math.ceil((double) bytes / (1024 * 1024)));
   }
}
