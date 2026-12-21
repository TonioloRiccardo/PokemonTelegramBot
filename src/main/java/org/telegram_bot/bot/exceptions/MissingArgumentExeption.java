package org.telegram_bot.bot.exceptions;

public class MissingArgumentExeption extends RuntimeException {
    public MissingArgumentExeption(String commandPhrase) {
        super(commandPhrase + " -> argument missing");
    }
}
