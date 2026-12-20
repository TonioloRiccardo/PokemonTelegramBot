package org.telegram_bot.bot;

import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram_bot.api.PokemonAPI;
import org.telegram_bot.configuration.ConfigurationManager;
import org.telegram_bot.api.records.finals.Pokemon;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.concurrent.ExecutionException;

public class TelegramBot implements LongPollingSingleThreadUpdateConsumer {
    TelegramClient telegramClient = new OkHttpTelegramClient(ConfigurationManager.getInstance().getBotToken());
    PokemonAPI api = new PokemonAPI();

    public TelegramBot() {
        IO.println("Bot avviato correttamente\n");
    }

    @Override
    public void consume(Update update) {
        // We check if the update has a message and the message has text
        if (update.hasMessage() && update.getMessage().hasText()) {
            // Create your send message object
            String text = "";
            try {
                Pokemon pokemon = api.getPokemonByName(update.getMessage().getText());
                sendImageFromUrl(pokemon.sprites().other().home().front_default(), String.valueOf(update.getMessage().getChatId()));
                text = pokemon.toString();
            } catch (RuntimeException | InterruptedException | URISyntaxException | IOException | ExecutionException e) {
                IO.println(e);
                text = "Il pokemon non esiste";
            }

            SendMessage sendMessage = new SendMessage(String.valueOf(update.getMessage().getChatId()), text);
            try {
                // Execute it
                telegramClient.execute(sendMessage);
            } catch (TelegramApiException e) {
                e.printStackTrace();
            }
        }
    }

    public void sendImageFromUrl(String url, String chatId) {
        // Use the builder to set required fields: chatId and photo
        SendPhoto sendPhotoRequest = SendPhoto.builder()
                .chatId(chatId)
                .photo(new InputFile(url))
                .build();

        try {
            telegramClient.execute(sendPhotoRequest);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    public void shutdown() {
        IO.println("\nSpegnimento bot...");
        api.shutdown();
        IO.println("Bot spento");
    }
}
