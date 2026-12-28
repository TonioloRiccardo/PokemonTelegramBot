package org.telegram_bot.bot.commands.base;

import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram_bot.bot.commands.pokemon_teams.EditPokemonTeamsCommand;
import org.telegram_bot.bot.commands.pokemon_user.CreateUserCommand;
import org.telegram_bot.bot.commands.pokemon_user.EditUserCommand;
import org.telegram_bot.bot.commands.utils.HelpCommand;
import org.telegram_bot.bot.commands.pokemon_utils.PokemonInfoCommand;
import org.telegram_bot.bot.helpers.BotHelper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class CommandsManager {
    private final Map<String, Command> commands = new LinkedHashMap<>();
    private final TelegramClient telegramClient;

    private static Map<Long, CommandAction> pendingCommands = new HashMap<>();

    public CommandsManager(TelegramClient telegramClient) {
        this.telegramClient = telegramClient;

        // Registri i comandi una volta sola
        registerCommand(new HelpCommand(this));
        registerCommand(new PokemonInfoCommand());
        registerCommand(new CreateUserCommand());
        registerCommand(new EditUserCommand());
        registerCommand(new EditPokemonTeamsCommand());

        exportBotFatherCommands();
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

        if(pendingCommands.containsKey(chatId)) {
            CommandAction pending = pendingCommands.remove(chatId);

            if (!commandPhrase.startsWith("/") || commandPhrase.equals("/empty")) {
                Command command = commands.get(pending.command());
                if (command != null) {
                    command.runPending(telegramClient, update, pending.action(), parts);
                }
                return;
            }
        }

        Command command = commands.get(commandPhrase);
        if (command == null) {
            BotHelper.sendMessage("Comando non riconosciuto: " + commandPhrase, telegramClient, chatId);
            return;
        }

        // Prende tutto ciò che viene dopo la prima parola (se non c'è nulla, restituisce array vuoto)
        String[] args = Arrays.copyOfRange(parts, 1, parts.length);

        command.run(telegramClient, update, args);
    }

    public void handleCallback(Update update, String callbackData) throws TelegramApiException {
        long chatId = update.getCallbackQuery().getMessage().getChatId();

        pendingCommands.remove(chatId);

        // 2. AnswerCallbackQuery (per togliere l'animazione di caricamento sul bottone)
        AnswerCallbackQuery answer = AnswerCallbackQuery.builder()
                .callbackQueryId(update.getCallbackQuery().getId())
                .build();
        telegramClient.execute(answer);

        String[] data = callbackData.split(" ", 2);
        if (data.length < 2) return;

        Command command = commands.get(data[0].toLowerCase());
        if (command != null) {
            command.runCallback(telegramClient, update, data[1]);
        }
    }

    public static void addPendingCommands(long chatId, String commandPhrase, String commandAction) {
        pendingCommands.put(chatId, new CommandAction(commandPhrase, commandAction));
    }

    private void exportBotFatherCommands() {
        StringBuilder sb = new StringBuilder();

        for (Command command : commands.values()) {
            String name = command.commandPhrase.startsWith("/")
                    ? command.commandPhrase.substring(1)
                    : command.commandPhrase;

            sb.append(name.toLowerCase())
                    .append(" - ")
                    .append(command.description())
                    .append(System.lineSeparator());
        }

        Path filePath = Path.of("botfather_commands.txt");
        try {
            Files.writeString(filePath, sb.toString(), StandardCharsets.UTF_8);
            System.out.println("Comandi per BotFather salvati in: " + filePath.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("Errore durante il salvataggio dei comandi: " + e.getMessage());
        }
    }
}