package org.telegram_bot;

import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram_bot.bot.TelegramBot;
import org.telegram_bot.bot.utils.LoggerBot;
import org.telegram_bot.configuration.ConfigurationManager;
import org.telegram_bot.utils.LoggerApp;

public class Main {
    static void main() {
        try {
            TelegramBot bot = new TelegramBot();

            TelegramBotsLongPollingApplication botsApplication = new TelegramBotsLongPollingApplication();
            botsApplication.registerBot(ConfigurationManager.getInstance().getBotToken(), bot);


            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                LoggerBot.info("Chiusura in corso...");
                bot.shutdown();
            }));

        } catch (TelegramApiException e) {
            e.printStackTrace();
        }

    }
}
