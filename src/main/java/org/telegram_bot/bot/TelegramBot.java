package org.telegram_bot.bot;

import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram_bot.api.PokemonAPI;
import org.telegram_bot.bot.commands.base.CommandsManager;
import org.telegram_bot.bot.utils.LoggerBot;
import org.telegram_bot.configuration.ConfigurationManager;
import org.telegram_bot.database.Database;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TelegramBot implements LongPollingSingleThreadUpdateConsumer {
    TelegramClient telegramClient = new OkHttpTelegramClient(ConfigurationManager.getInstance().getBotToken());
    PokemonAPI api = PokemonAPI.getInstance();

    CommandsManager commandsManager = new CommandsManager(telegramClient);

    ExecutorService threadPool = Executors.newFixedThreadPool(8);

    public TelegramBot() {
        LoggerBot.info("Bot avviato correttamente\n");
    }

    @Override
    public void consume(Update update) {
        // We check if the update has a message and the message has text
        if (update.hasMessage() && update.getMessage().hasText()) {
            threadPool.submit(() -> {
                try {
                    commandsManager.handleInput(update);
                } catch (TelegramApiException e) {
                    LoggerBot.error("Errore con telegram", e);
                }
            });
        }
        else if(update.hasCallbackQuery()) {
            CallbackQuery callback = update.getCallbackQuery();

            threadPool.submit(() -> {
                try {
                    commandsManager.handleCallback(update, callback.getData());
                } catch (TelegramApiException e) {
                    LoggerBot.error("Errore con telegram", e);
                }
            });
        }
    }

    public void shutdown() {
        LoggerBot.info("Spegnimento bot...");
        api.shutdown();
        threadPool.shutdown();
        LoggerBot.info("Bot spento");
    }
}
