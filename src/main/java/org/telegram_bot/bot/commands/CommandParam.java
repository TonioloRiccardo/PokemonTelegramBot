package org.telegram_bot.bot.commands;

public record CommandParam(String name, String description, boolean required) {
}
