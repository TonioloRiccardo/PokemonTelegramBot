package org.telegram_bot.bot.commands.pokemon_utils;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram_bot.api.PokemonAPI;
import org.telegram_bot.api.records.finals.Pokemon;
import org.telegram_bot.api.utils.LoggerApi;
import org.telegram_bot.bot.commands.base.Command;
import org.telegram_bot.bot.commands.base.CommandParam;
import org.telegram_bot.bot.commands.base.CommandsManager;
import org.telegram_bot.bot.exceptions.MissingArgumentExeption;
import org.telegram_bot.bot.helpers.BotHelper;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class PokemonInfoCommand extends Command {

    public PokemonInfoCommand() {
        super("/info", true);
    }

    private final PokemonAPI api = PokemonAPI.getInstance();

    private static final String WAIT_POKEMON = "wait_pokemon";

    @Override
    public void run(TelegramClient telegramClient, Update update, String[] args) throws TelegramApiException {
        long chatId = update.getMessage().getChatId();

        BotHelper botHelper = new BotHelper(telegramClient, chatId);

        if(args.length <= 0) {
            botHelper.sendMessage("Inserisci un pokemon da cercare (nome/id)");
            CommandsManager.addPendingCommands(update.getMessage().getChatId(), commandPhrase, WAIT_POKEMON);
            return;
        }

        try {
            Pokemon pokemon = api.getPokemonByName(args[0]);

            botHelper.sendImageFromBuffered(pokemon.sprite());
            botHelper.sendMessage(pokemon.toString());

        } catch (RuntimeException | InterruptedException | URISyntaxException | IOException | ExecutionException e) {
            botHelper.sendMessage("Il pokemon non esiste");
            LoggerApi.error("Il pokemon richiesto non esiste", e);
        }
    }

    @Override
    public void runPending(TelegramClient telegramClient, Update update, String action, String[] input) throws TelegramApiException {
        if (WAIT_POKEMON.equals(action)) {
            run(telegramClient, update, input);
        }
    }

    @Override
    public String description() {
        return "Ottieni le info di un pokemon";
    }

    @Override
    public List<CommandParam> params() {
        return List.of(
                new CommandParam("pokemon", "nome/id del pokemon da cercare", true)
        );
    }
}
