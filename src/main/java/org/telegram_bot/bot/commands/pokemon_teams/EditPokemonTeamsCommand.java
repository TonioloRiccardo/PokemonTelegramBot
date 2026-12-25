package org.telegram_bot.bot.commands.pokemon_teams;

import org.apache.commons.lang3.StringUtils;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram_bot.api.PokemonAPI;
import org.telegram_bot.api.records.finals.Pokemon;
import org.telegram_bot.bot.commands.base.Command;
import org.telegram_bot.bot.commands.base.CommandsManager;
import org.telegram_bot.bot.helpers.BotHelper;
import org.telegram_bot.database.Database;
import org.telegram_bot.database.TeamSlot;
import org.telegram_bot.database.User;

import java.io.IOException;
import java.net.URISyntaxException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;

public class EditPokemonTeamsCommand extends Command {
    public EditPokemonTeamsCommand() {
        super("/editteam");
    }

    private static final String EDIT_POKEMON = "edit_pokemon";

    @Override
    public void run(TelegramClient telegramClient, Update update, String[] args) throws TelegramApiException {
        Database db = Database.getInstance();
        long userId = update.getMessage().getFrom().getId();
        long chatId = update.getMessage().getChatId();
        BotHelper botHelper = new BotHelper(telegramClient, chatId);

        ArrayList<TeamSlot> team;
        try {
            team = db.getUserPersonalTeam(userId);
            if (team.size() < 6) {
                team = db.addNewPersonalTeam(userId);
                botHelper.sendMessage("Team creato con successo!");
            }
        } catch (SQLException e) {
            System.err.println("Errore durante la richiesta del team personale: " + e);
            botHelper.sendMessage("Errore durante la richiesta del team personale. Riprova più tardi.");
            return;
        }

        InlineKeyboardMarkup.InlineKeyboardMarkupBuilder kb = InlineKeyboardMarkup.builder();

        for (TeamSlot slot : team) {
            String label = "Vuoto";
            if (slot.pokemon_id() != -1) {
                try {
                    Pokemon p = PokemonAPI.getInstance().getPokemonByName(String.valueOf(slot.pokemon_id()));
                    label = StringUtils.capitalize(p.name());
                } catch (InterruptedException | URISyntaxException | IOException | ExecutionException e) {
                    label = "ID " + slot.pokemon_id();
                }
            }

            kb.keyboardRow(new InlineKeyboardRow(
                    InlineKeyboardButton.builder()
                            .text(slot.team_position() + " - " + label)
                            .callbackData(inlineMarkupCallback(EDIT_POKEMON + ":" + slot.team_position()))
                            .build()
            ));
        }

        telegramClient.execute(SendMessage.builder()
                .chatId(chatId)
                .text("Team personale:")
                .replyMarkup(kb.build())
                .build());
    }

    @Override
    public void runCallback(TelegramClient telegramClient, Update update, String callbackCommand) throws TelegramApiException {
        long chatId = update.getCallbackQuery().getMessage().getChatId();
        String[] parts = callbackCommand.split(":");

        if (EDIT_POKEMON.equals(parts[0]) && parts.length == 2) {
            int slotPosition = Integer.parseInt(parts[1]);
            BotHelper.sendMessage("Inserisci il nome o ID del pokemon per lo slot " + slotPosition + ":", telegramClient, chatId);
            CommandsManager.addPendingCommands(chatId, commandPhrase, callbackCommand);
        }
    }

    @Override
    public void runPending(TelegramClient telegramClient, Update update, String action, String[] input) throws TelegramApiException {
        long chatId = update.getMessage().getChatId();
        long userId = update.getMessage().getFrom().getId();
        String[] parts = action.split(":");

        if (!EDIT_POKEMON.equals(parts[0]) || parts.length != 2) return;

        int slotPosition = Integer.parseInt(parts[1]);
        String name = input[0].trim().toLowerCase();

        try {
            Pokemon pokemon = PokemonAPI.getInstance().getPokemonByName(name);
            Database.getInstance().updateTeamSlot(userId, slotPosition, pokemon.id());
            BotHelper.sendMessage("Slot " + slotPosition + " aggiornato con " + StringUtils.capitalize(pokemon.name()) + "!", telegramClient, chatId);
        } catch (RuntimeException | InterruptedException | URISyntaxException | IOException | ExecutionException e) {
            BotHelper.sendMessage("Il pokemon non esiste", telegramClient, chatId);
        } catch (SQLException e) {
            BotHelper.sendMessage("Errore con il salvataggio del pokemon", telegramClient, chatId);
        }
    }

    @Override
    public String description() {
        return "Modifica il tuo team";
    }
}
