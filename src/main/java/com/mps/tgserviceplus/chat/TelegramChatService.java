package com.mps.tgserviceplus.chat;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
class TelegramChatService {

    private final TelegramChatRepository repository;

    @Transactional
    TelegramChatEntity createChat(TelegramChatRequest request) {

        if (repository.existsByChatId(request.getChatId())) {
            throw new IllegalArgumentException("Chat already exists");
        }

        TelegramChatEntity chat = new TelegramChatEntity();
        chat.setChatName(request.getChatName());
        chat.setChatId(request.getChatId());
        chat.setChatType(request.getChatType());
        chat.setUsername(request.getUsername());

        return repository.save(chat);
    }
}