package com.mps.tgserviceplus.batchupdate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface TelegramMessageRepository extends JpaRepository<TelegramMessageEntity, Long> {

    // Fetch message by chat_id and telegram message_id
    Optional<TelegramMessageEntity> findByChatIdAndMessageId(Long chatId, Long messageId);

    // Check if message exists
    boolean existsByChatIdAndMessageId(Long chatId, Long messageId);
    Optional<TelegramMessageEntity> findTopByChatIdOrderByMessageIdDesc(Long chatId);

    @Query("SELECT MAX(e.messageId) FROM TelegramMessageEntity e WHERE e.chatId = :chatId")
    Optional<Long> findLatestIdByChatId(Long chatId);
}