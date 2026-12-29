package org.telegram_bot.api.utils;

import org.telegram_bot.utils.LoggerApp;

public class LoggerApi {
    private static final LoggerApp LOG = new LoggerApp("API");

    public static void cacheHit(String key) {
        LOG.info("CACHE HIT: " + key);
    }

    public static void request(String endpoint, long elapsedMs) {
        LOG.info("GET " + endpoint + " (" + elapsedMs + " ms)");
    }

    public static void error(String message, Throwable t) {
        LOG.error(message, t);
    }
}