package org.telegram_bot.bot.commands;

import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram_bot.api.PokemonAPI;
import org.telegram_bot.api.records.finals.Pokemon;
import org.telegram_bot.bot.exceptions.MissingArgumentExeption;
import org.telegram_bot.bot.helpers.BotHelper;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class PokemonInfoCommand extends Command {

    public PokemonInfoCommand() {
        super("/info");
    }

    private final PokemonAPI api = PokemonAPI.getInstance();

    @Override
    public void run(TelegramClient telegramClient, Update update, String[] args) throws TelegramApiException {
        long chatId = update.getMessage().getChatId();

        BotHelper botHelper = new BotHelper(telegramClient, chatId);

        if(args.length <= 0) {
            System.err.println(new MissingArgumentExeption(commandPhrase));
            botHelper.sendMessage("Devi inserire un pokemon da cercare (nome/id)");
            return;
        }

        try {
            Pokemon pokemon = api.getPokemonByName(args[0]);

            botHelper.sendImageFromUrl(pokemon.sprite_url());
            botHelper.sendMessage(pokemon.toString());

        } catch (RuntimeException | InterruptedException | URISyntaxException | IOException | ExecutionException e) {
            System.err.println(e);

            botHelper.sendMessage("Il pokemon non esiste");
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
