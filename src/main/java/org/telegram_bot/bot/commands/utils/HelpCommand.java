package org.telegram_bot.bot.commands.utils;

import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram_bot.bot.commands.base.Command;
import org.telegram_bot.bot.commands.base.CommandParam;
import org.telegram_bot.bot.commands.base.CommandsManager;
import org.telegram_bot.bot.helpers.BotHelper;

import java.util.List;
import java.util.Map;

public class HelpCommand extends Command {
    CommandsManager commandsManager;

    public HelpCommand(CommandsManager commandsManager) {
        super("/help", true);
        this.commandsManager = commandsManager;
    }

    @Override
    public void run(TelegramClient telegramClient, Update update, String[] args) throws TelegramApiException {
        BotHelper botHelper = new BotHelper(telegramClient, update.getMessage().getChatId());

        String message = "TELEGRAM POKEDEX - By RedFire08_7\n\n\n";

        Map<String, Command> commands = commandsManager.getCommands();

        if(args.length <= 0) {
            for(String commandPhrase: commands.keySet()) {
                message += "- " + commands.get(commandPhrase).help() + "\n\n";
            }
        }
        else {
            Command command = commands.get(args[0].toLowerCase());
            if(command == null)
            {
                botHelper.sendMessage("Help: comando " + args[0] + " non trovato");
                return;
            }

            message += "- " + command.help() + "\n";
        }

        botHelper.sendMessage(message);

    }

    @Override
    public String description() {
        return "Aiuta con l'utilizzo dei comandi";
    }

    @Override
    public List<CommandParam> params() {
        return List.of(
                new CommandParam("comando", "nome del comando da cercare", false)
        );
    }
}
