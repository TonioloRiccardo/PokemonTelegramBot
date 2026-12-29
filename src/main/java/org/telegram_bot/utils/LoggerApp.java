package org.telegram_bot.utils;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class LoggerApp {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final String module;

    public LoggerApp(String module) {
        this.module = module;
    }

    public void info(String message) {
        log("INFO", message);
    }

    public void error(String message, Throwable t) {
        log("ERROR", message + (t != null ? " | " + t.getMessage() : ""));
    }

    private synchronized void log(String level, String message) {
        String line = String.format("[%s] [%-5s] [%-3s] %s",
                LocalTime.now().format(TIME_FMT), level, module, message);

        if ("ERROR".equals(level)) {
            System.err.println(line);
        } else {
            System.out.println(line);
        }
    }
}