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
import org.telegram_bot.bot.commands.CommandsManager;
import org.telegram_bot.configuration.ConfigurationManager;
import org.telegram_bot.api.records.finals.Pokemon;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.concurrent.ExecutionException;

public class TelegramBot implements LongPollingSingleThreadUpdateConsumer {
    TelegramClient telegramClient = new OkHttpTelegramClient(ConfigurationManager.getInstance().getBotToken());
    PokemonAPI api = PokemonAPI.getInstance();

    CommandsManager commandsManager = new CommandsManager(telegramClient);

    public TelegramBot() {
        IO.println("Bot avviato correttamente\n");
    }

    @Override
    public void consume(Update update) {
        // We check if the update has a message and the message has text
        if (update.hasMessage() && update.getMessage().hasText()) {
            try {
                commandsManager.handleInput(update);
            } catch (TelegramApiException e) {
                System.err.println(e);
            }
        }
    }

    public void shutdown() {
        IO.println("\nSpegnimento bot...");
        api.shutdown();
        IO.println("Bot spento");
    }
}
