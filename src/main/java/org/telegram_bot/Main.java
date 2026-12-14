package org.telegram_bot;

import io.github.cdimascio.dotenv.Dotenv;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class Main {
    static void main() {
        try {
            TelegramBotsLongPollingApplication botsApplication = new TelegramBotsLongPollingApplication();
            botsApplication.registerBot(ConfigurationManager.getInstance().getBotToken(), new TelegramBot());
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}
