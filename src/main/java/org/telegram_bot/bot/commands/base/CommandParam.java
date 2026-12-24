package org.telegram_bot.bot.commands.base;

public record CommandParam(String name, String description, boolean required) {
}
