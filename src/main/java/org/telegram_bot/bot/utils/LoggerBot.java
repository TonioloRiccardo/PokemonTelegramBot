package org.telegram_bot.bot.utils;

import org.telegram_bot.database.User;
import org.telegram_bot.utils.LoggerApp;

public class LoggerBot {
    private static final LoggerApp LOG = new LoggerApp("BOT");

    public static void info(User user, String action) {
        LOG.info(formatUser(user) + " -> " + action);
    }

    public static void info(String message) {
        LOG.info(message);
    }

    public static void error(String message, Throwable t) {
        LOG.error(message, t);
    }

    public static void infoPending(User user, String pendingCommand, String action, String input) {
        LOG.info(formatUser(user) + " -> [PENDING " + pendingCommand + "] " + action + " = " + input);
    }

    public static void infoAddedPending(long chatId, String pendingCommand, String action) {
        LOG.info("chatId: " + chatId + " -> [ADDED PENDING " + pendingCommand + "] " + action);
    }

    public static void infoCallback(User user, String callbackCommand, String action) {
        LOG.info(formatUser(user) + " -> [CALLBACK " + callbackCommand + "] " + action);
    }

    private static String formatUser(User user) {
        if (user == null) return "Unknown";
        return user.getUsername() + " (" + user.getUserId() + ")";
    }
}