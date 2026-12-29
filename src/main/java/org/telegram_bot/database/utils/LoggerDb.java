package org.telegram_bot.database.utils;

import org.telegram_bot.utils.LoggerApp;

public class LoggerDb {
    private static final LoggerApp LOG = new LoggerApp("DB");

    public static void info(String action) {
        LOG.info(action);
    }

    public static void info(long userId, String action) {
        LOG.info("user_id=" + userId + " -> " + action);
    }

    public static void error(String message, Throwable t) {
        LOG.error(message, t);
    }
}