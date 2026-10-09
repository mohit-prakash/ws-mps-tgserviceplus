package com.mps.tgserviceplus.botservice;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TelegramBotRepository extends JpaRepository<TelegramBotEntity, Long> {

    Optional<TelegramBotEntity> findByBotName(String botName);

    Optional<TelegramBotEntity> findByBotUsername(String botUsername);

    List<TelegramBotEntity> findByIsActiveTrue();

    boolean existsByBotTokenHash(String botTokenHash);
}