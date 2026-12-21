package org.telegram_bot.bot.helpers;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

public class BotHelper {
    TelegramClient telegramClient;
    long chatId;

    public BotHelper(TelegramClient telegramClient, long chatId) {
        this.telegramClient = telegramClient;
        this.chatId = chatId;
    }

    public void sendImageFromUrl(String url) throws TelegramApiException {
        BotHelper.sendImageFromUrl(url, telegramClient, chatId);
    }

    public void sendMessage(String message) throws TelegramApiException {
        BotHelper.sendMessage(message, telegramClient, chatId);
    }

    public static void sendImageFromUrl(String url, TelegramClient telegramClient, long chatId) throws TelegramApiException {
        // Use the builder to set required fields: chatId and photo
        SendPhoto sendPhotoRequest = SendPhoto.builder()
                .chatId(chatId)
                .photo(new InputFile(url))
                .build();

        telegramClient.execute(sendPhotoRequest);
    }

    public static void sendMessage(String message, TelegramClient telegramClient, long chatId) throws TelegramApiException {
        SendMessage sendMessage = new SendMessage(String.valueOf(chatId), message);
        telegramClient.execute(sendMessage);
    }
}
