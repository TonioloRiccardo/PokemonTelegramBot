package org.telegram_bot.bot.commands;

import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram_bot.bot.helpers.BotHelper;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class CommandsManager {
    private final Map<String, Command> commands = new HashMap<>();
    private final TelegramClient telegramClient;

    public CommandsManager(TelegramClient telegramClient) {
        this.telegramClient = telegramClient;

        // Registri i comandi una volta sola
        registerCommand(new HelpCommand(this));
        registerCommand(new PokemonInfoCommand());
    }

    public Map<String, Command> getCommands() {
        return commands;
    }

    private void registerCommand(Command command) {
        commands.put(command.commandPhrase.toLowerCase(), command);
    }

    public void handleInput(Update update) throws TelegramApiException {
        long chatId = update.getMessage().getChatId();
        String input = update.getMessage().getText();

        if (input == null || input.trim().isEmpty()) {
            BotHelper.sendMessage("Comando vuoto", telegramClient, chatId);
            return;
        }

        // \\s+ divide su uno o più spazi consecutivi (evita bug con doppi spazi)
        String[] parts = input.trim().split("\\s+");
        String commandPhrase = parts[0].toLowerCase();

        Command command = commands.get(commandPhrase);
        if (command == null) {
            BotHelper.sendMessage("Comando non riconosciuto: " + commandPhrase, telegramClient, chatId);
            return;
        }

        // Prende tutto ciò che viene dopo la prima parola (se non c'è nulla, restituisce array vuoto)
        String[] args = Arrays.copyOfRange(parts, 1, parts.length);

        command.run(telegramClient, update, args);
    }
}