package org.telegram_bot.bot.commands.base;

import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram_bot.bot.commands.pokemon_battle.BattleCommand;
import org.telegram_bot.bot.commands.pokemon_battle.JoinBattleCommand;
import org.telegram_bot.bot.commands.pokemon_teams.EditPokemonTeamsCommand;
import org.telegram_bot.bot.commands.pokemon_user.CreateUserCommand;
import org.telegram_bot.bot.commands.pokemon_user.EditUserCommand;
import org.telegram_bot.bot.commands.utils.HelpCommand;
import org.telegram_bot.bot.commands.pokemon_utils.PokemonInfoCommand;
import org.telegram_bot.bot.helpers.BotHelper;
import org.telegram_bot.bot.utils.LoggerBot;
import org.telegram_bot.database.Database;
import org.telegram_bot.database.User;
import org.telegram_bot.database.utils.LoggerDb;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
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
        //registerCommand(new CreateUserCommand());
        registerCommand(new EditUserCommand());
        registerCommand(new EditPokemonTeamsCommand());
        registerCommand(new JoinBattleCommand());

        registerCommand(new BattleCommand());

        //exportBotFatherCommands();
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

        long userId = update.getMessage().getFrom().getId();
        String username = update.getMessage().getFrom().getUserName();
        if (username == null || username.isBlank()) {
            username = update.getMessage().getFrom().getFirstName();
        }

        User user = null;
        try {
            Database.getInstance().ensureUserExists(userId, username);
            user = Database.getInstance().getUser(userId);
        } catch (SQLException e) {
            LoggerDb.error("Non è stato possibile recuperare o creare l'utente", e);
        }


        if (input == null || input.trim().isEmpty()) {
            BotHelper.sendMessage("Comando vuoto", telegramClient, chatId);
            LoggerBot.info(user, "Comando vuoto");
            return;
        }

        // \\s+ divide su uno o più spazi consecutivi (evita bug con doppi spazi)
        String[] parts = input.trim().split("\\s+");
        String commandPhrase = parts[0].toLowerCase();

        if(pendingCommands.containsKey(chatId)) {
            CommandAction pending = pendingCommands.remove(chatId);

            Command command = commands.get(pending.command());
            if (command != null) {
                LoggerBot.infoPending(user, command.commandPhrase, pending.action(), commandPhrase);
                command.runPending(telegramClient, update, pending.action(), parts);
            }
            return;
        }

        Command command = commands.get(commandPhrase);
        if (command == null || !command.canBeCalled) {
            BotHelper.sendMessage("Comando non riconosciuto: " + commandPhrase, telegramClient, chatId);
            LoggerBot.info(user, "Comando non riconosciuto (" + commandPhrase + ")");
            return;
        }

        // Prende tutto ciò che viene dopo la prima parola (se non c'è nulla, restituisce array vuoto)
        String[] args = Arrays.copyOfRange(parts, 1, parts.length);

        LoggerBot.info(user, input);
        command.run(telegramClient, update, args);
    }

    public void handleCallback(Update update, String callbackData) throws TelegramApiException {
        long chatId = update.getCallbackQuery().getMessage().getChatId();

        long userId = update.getCallbackQuery().getFrom().getId();
        String username = update.getCallbackQuery().getFrom().getUserName();
        if (username == null || username.isBlank()) {
            username = update.getCallbackQuery().getFrom().getFirstName();
        }

        User user = null;
        try {
            Database.getInstance().ensureUserExists(userId, username);
            user = Database.getInstance().getUser(userId);
        } catch (SQLException e) {
            LoggerDb.error("Non è stato possibile recuperare o creare l'utente", e);
        }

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
            LoggerBot.infoCallback(user, command.commandPhrase, data[1]);
            command.runCallback(telegramClient, update, data[1]);
        }
    }

    public static void addPendingCommands(long chatId, String commandPhrase, String commandAction) {
        LoggerBot.infoAddedPending(chatId, commandPhrase, commandAction);
        pendingCommands.put(chatId, new CommandAction(commandPhrase, commandAction));
    }

    public static void removePendingCommands(long chatId) {
        pendingCommands.remove(chatId);
    }

    private void exportBotFatherCommands() {
        StringBuilder sb = new StringBuilder();

        for (Command command : commands.values()) {
            if(!command.canBeCalled) continue;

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
            LoggerBot.info("Comandi per BotFather salvati in: " + filePath.toAbsolutePath());
        } catch (IOException e) {
            LoggerBot.error("Errore durante il salvataggio dei comandi", e);
        }
    }
}