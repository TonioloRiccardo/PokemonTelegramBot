package org.telegram_bot;

import io.github.cdimascio.dotenv.Dotenv;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class Main {
    static void main() {
        try {
            TelegramBot bot = new TelegramBot();

            TelegramBotsLongPollingApplication botsApplication = new TelegramBotsLongPollingApplication();
            botsApplication.registerBot(ConfigurationManager.getInstance().getBotToken(), bot);


            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                IO.println("Chiusura in corso...");
                bot.shutdown();
            }));

        } catch (TelegramApiException e) {
            e.printStackTrace();
        }

    }
}
