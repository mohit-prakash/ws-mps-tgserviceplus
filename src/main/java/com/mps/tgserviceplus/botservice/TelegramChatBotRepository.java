package com.mps.tgserviceplus.botservice;

import com.mps.tgserviceplus.chat.TelegramChatEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface TelegramChatBotRepository
        extends JpaRepository<TelegramChatBotEntity, Long> {

    boolean existsByChatAndBot(TelegramChatEntity chat, TelegramBotEntity bot);

    Optional<TelegramChatBotEntity> findByChatAndIsDefaultTrue(TelegramChatEntity chat);

    List<TelegramChatBotEntity> findByChat(TelegramChatEntity chat);

    @Modifying
    @Query("""
    UPDATE TelegramChatBotEntity cb
    SET cb.isDefault = false
    WHERE cb.chat.id = :chatId
    """)
    void clearDefaultBot(Long chatId);

    @Query("""
    SELECT cb.bot.botToken
    FROM TelegramChatBotEntity cb
    WHERE cb.chat.chatId = :chatId
      AND cb.isDefault = true
    """)
    Optional<String> findDefaultBotToken(Long chatId);
}