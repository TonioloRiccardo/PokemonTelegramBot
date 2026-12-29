package org.telegram_bot.bot.helpers;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram_bot.bot.utils.LoggerBot;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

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

    public void sendImageFromBuffered(BufferedImage image) throws TelegramApiException {
        BotHelper.sendImageFromBuffered(image, telegramClient, chatId);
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

    public static void sendImageFromBuffered(BufferedImage image, TelegramClient telegramClient, long chatId) throws TelegramApiException {
        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            // 1. Scrive la BufferedImage nello stream in formato PNG (o "jpg")
            ImageIO.write(image, "png", os);

            // 2. Crea l'InputStream dai byte generati in memoria
            try (InputStream is = new ByteArrayInputStream(os.toByteArray())) {
                // Use the builder to set required fields: chatId and photo
                SendPhoto sendPhotoRequest = SendPhoto.builder()
                        .chatId(chatId)
                        .photo(new InputFile(is, "image.png"))
                        .build();

                telegramClient.execute(sendPhotoRequest);
            }
        } catch (IOException e) {
            LoggerBot.error("Impossibile inviare l'immagine", e);
        }

    }

    public static void sendMessage(String message, TelegramClient telegramClient, long chatId) throws TelegramApiException {
        SendMessage sendMessage = new SendMessage(String.valueOf(chatId), message);
        telegramClient.execute(sendMessage);
    }
}
