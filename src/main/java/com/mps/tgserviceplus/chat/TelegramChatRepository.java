package com.mps.tgserviceplus.chat;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TelegramChatRepository extends JpaRepository<TelegramChatEntity, Long> {

    Optional<TelegramChatEntity> findByChatId(Long chatId);
    Optional<TelegramChatEntity>  findByChatName(String chatName);
    boolean existsByChatId(Long chatId);
}