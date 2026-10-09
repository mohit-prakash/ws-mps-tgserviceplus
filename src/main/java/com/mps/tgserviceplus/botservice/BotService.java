package com.mps.tgserviceplus.botservice;

import com.mps.tgserviceplus.chat.TelegramChatEntity;
import com.mps.tgserviceplus.chat.TelegramChatRepository;
import com.mps.tgserviceplus.util.CryptoUtil;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@RequiredArgsConstructor
@Service
public class BotService {

    private final TelegramChatRepository chatRepository;
    private final TelegramBotRepository botRepository;
    private final TelegramChatBotRepository chatBotRepository;
    private final RestTemplate restTemplate;
    private final CryptoUtil cryptoUtil;

    @Transactional
    public TelegramBotEntity registerBot(String botToken) {

        //tokenHash is only to validate token is already registered or not. We are not storing the actual token in DB for security reasons. Instead we are storing the encrypted token.
        String tokenHash = DigestUtils.sha256Hex(botToken);

        if (botRepository.existsByBotTokenHash(tokenHash)) {
            throw new IllegalStateException("Bot already registered");
        }

        String url = "https://api.telegram.org/bot" + botToken + "/getMe";

        TelegramGetMeResponse response;
        try {
            response = restTemplate.getForObject(url, TelegramGetMeResponse.class);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid bot token or Telegram API unreachable");
        }

        if (response == null || !response.isOk()) {
            throw new IllegalArgumentException("Invalid bot token");
        }

        TelegramGetMeResponse.Result result = response.getResult();

        TelegramBotEntity bot = new TelegramBotEntity();
        bot.setBotToken(cryptoUtil.encrypt(botToken));
        bot.setBotName(result.getFirst_name());
        bot.setBotUsername(result.getUsername());
        bot.setBotTokenHash(tokenHash);
        bot.setIsActive(true);
//        bot.setIsActive(Boolean.TRUE.equals(result.getCan_join_groups()));
        bot.setDescription("Registered Successfully");

        return botRepository.save(bot);
    }

    @Transactional
    public void linkBotToChat(String chatName, String botName, boolean makeDefault) {

        TelegramChatEntity chat = chatRepository.findByChatName(chatName)
                .orElseThrow(() -> new IllegalArgumentException("Chat not found: " + chatName));

        TelegramBotEntity bot = botRepository.findByBotName(botName)
                .orElseThrow(() -> new IllegalArgumentException("Bot not found: " + botName));


        if (!bot.getIsActive()) {
            throw new IllegalStateException("Bot is inactive");
        }

        if (chatBotRepository.existsByChatAndBot(chat, bot)) {
            throw new IllegalStateException("Bot already linked to chat");
        }
        if (!validateBotAccess(chat,bot)){
            throw new IllegalStateException("Bot is not linked with this group or channel");
        }
        if (makeDefault) {
            chatBotRepository.clearDefaultBot(chat.getId());
        }

        TelegramChatBotEntity link = new TelegramChatBotEntity();
        link.setChat(chat);
        link.setBot(bot);
        link.setIsDefault(makeDefault);

        chatBotRepository.save(link);
    }

    private boolean validateBotAccess(TelegramChatEntity chat, TelegramBotEntity bot) {
        String url = "https://api.telegram.org/bot" + cryptoUtil.decrypt(bot.getBotToken()) + "/sendMessage?chat_id=" + chat.getChatId() + "&text=Hello, I am tgservice_bot!!. Sent using bot: "+bot.getBotName()+" to validate access";
        Map<String, Object> response = null;
        try {
            response = restTemplate.getForObject(url, Map.class);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid bot token or Telegram API unreachable");
        }
        if (response == null) {
            return false;
        }
        Object ok = response.get("ok");
        return ok instanceof Boolean && (Boolean) ok;
    }
}