package com.mps.tgserviceplus.batchupdate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    @Query("""
        SELECT m.messageId
        FROM TelegramMessageEntity m
        WHERE m.chatId = :chatId
        ORDER BY m.updatedAt DESC, m.messageId DESC
        """)
    Page<Long> findMessageIdsByChatId(
            @Param("chatId") Long chatId,
            Pageable pageable
    );
}