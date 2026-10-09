package com.mps.tgserviceplus.telegramapi;

public enum TelegramMediaType {

    AUDIO("sendAudio", "audio"),
    VIDEO("sendVideo", "video"),
    DOCUMENT("sendDocument", "document"),
    PHOTO("sendPhoto","photo");

    private final String apiMethod;
    private final String multipartKey;

    TelegramMediaType(String apiMethod, String multipartKey) {
        this.apiMethod = apiMethod;
        this.multipartKey = multipartKey;
    }

    public String getApiMethod() {
        return apiMethod;
    }

    public String getMultipartKey() {
        return multipartKey;
    }
}