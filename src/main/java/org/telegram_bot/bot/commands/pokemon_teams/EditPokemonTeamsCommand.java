package org.telegram_bot.bot.commands.pokemon_teams;

import org.apache.commons.lang3.StringUtils;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageMedia;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaPhoto;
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
import org.telegram_bot.bot.helpers.TeamImageGenerator;
import org.telegram_bot.database.Database;
import org.telegram_bot.database.TeamSlot;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URISyntaxException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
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
        String trainerName = update.getMessage().getFrom().getFirstName();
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

        // Scarica/recupera dalla cache i Pokémon una sola volta per immagine + tastiera
        List<Pokemon> pokemons = PokemonAPI.getInstance().getPokemonsParallel(team);
        InlineKeyboardMarkup keyboard = buildTeamKeyboard(team, pokemons);

        try {
            byte[] pngBytes = TeamImageGenerator.generateTeamImage(trainerName, pokemons);

            telegramClient.execute(SendPhoto.builder()
                    .chatId(chatId)
                    .photo(new InputFile(new ByteArrayInputStream(pngBytes), "team.png"))
                    .caption("Team personale:")
                    .replyMarkup(keyboard)
                    .build());
        } catch (IOException e) {
            // Fallback al messaggio testuale se la generazione dell'immagine fallisce
            System.err.println("Errore generazione immagine team: " + e.getMessage());
            telegramClient.execute(SendMessage.builder()
                    .chatId(chatId)
                    .text("Team personale:")
                    .replyMarkup(keyboard)
                    .build());
        }
    }

    @Override
    public void runCallback(TelegramClient telegramClient, Update update, String callbackCommand) throws TelegramApiException {
        long chatId = update.getCallbackQuery().getMessage().getChatId();
        int messageId = update.getCallbackQuery().getMessage().getMessageId();
        String[] parts = callbackCommand.split(":");

        if (EDIT_POKEMON.equals(parts[0]) && parts.length == 2) {
            int slotPosition = Integer.parseInt(parts[1]);
            BotHelper.sendMessage("Inserisci il nome o ID del pokemon per lo slot " + slotPosition + ":", telegramClient, chatId);

            // Salviamo anche il messageId nella stringa action: "edit_pokemon:3:142"
            String pendingAction = callbackCommand + ":" + messageId;
            CommandsManager.addPendingCommands(chatId, commandPhrase, pendingAction);
        }
    }

    @Override
    public void runPending(TelegramClient telegramClient, Update update, String action, String[] input) throws TelegramApiException {
        long chatId = update.getMessage().getChatId();
        long userId = update.getMessage().getFrom().getId();
        String trainerName = update.getMessage().getFrom().getFirstName();
        String[] parts = action.split(":");

        if (!EDIT_POKEMON.equals(parts[0]) || parts.length != 3) return;

        int slotPosition = Integer.parseInt(parts[1]);
        int menuMessageId = Integer.parseInt(parts[2]);
        String name = input[0].trim().toLowerCase();

        try {
            Database db = Database.getInstance();
            Pokemon pokemon = PokemonAPI.getInstance().getPokemonByName(name);
            db.updateTeamSlot(userId, slotPosition, pokemon.id(), pokemon.name());

            // Rileggiamo il team aggiornato e aggiorniamo sia foto che tastiera del vecchio messaggio
            ArrayList<TeamSlot> updatedTeam = db.getUserPersonalTeam(userId);
            updateTeamMessage(telegramClient, chatId, menuMessageId, trainerName, updatedTeam);

            BotHelper.sendMessage("✅ Slot " + slotPosition + " aggiornato con " + StringUtils.capitalize(pokemon.name()) + "!", telegramClient, chatId);
        } catch (RuntimeException | InterruptedException | URISyntaxException | IOException | ExecutionException e) {
            BotHelper.sendMessage("Il pokemon non esiste", telegramClient, chatId);
        } catch (SQLException e) {
            BotHelper.sendMessage("Errore con il salvataggio del pokemon", telegramClient, chatId);
        }
    }

    private InlineKeyboardMarkup buildTeamKeyboard(ArrayList<TeamSlot> team, List<Pokemon> pokemons) {
        InlineKeyboardMarkup.InlineKeyboardMarkupBuilder kb = InlineKeyboardMarkup.builder();

        for (int i = 0; i < team.size(); i++) {
            TeamSlot slot = team.get(i);
            Pokemon pokemon = pokemons.get(i);

            String label;
            if (slot.pokemon_id() == -1) {
                label = "Vuoto";
            } else if (pokemon != null) {
                String emojis = pokemon.getTypesEmojis();
                label = emojis + " " + StringUtils.capitalize(pokemon.name());
            } else {
                label = StringUtils.capitalize(slot.pokemon_name());
            }

            kb.keyboardRow(new InlineKeyboardRow(
                    InlineKeyboardButton.builder()
                            .text(slot.team_position() + " - " + label)
                            .callbackData(inlineMarkupCallback(EDIT_POKEMON + ":" + slot.team_position()))
                            .build()
            ));
        }
        return kb.build();
    }

    private void updateTeamMessage(TelegramClient telegramClient, long chatId, int messageId, String trainerName, ArrayList<TeamSlot> team) {
        try {
            List<Pokemon> pokemons = PokemonAPI.getInstance().getPokemonsParallel(team);
            byte[] pngBytes = TeamImageGenerator.generateTeamImage(trainerName, pokemons);

            InputMediaPhoto media = InputMediaPhoto.builder()
                    .media(new ByteArrayInputStream(pngBytes), "team.png")
                    .caption("Team personale:")
                    .build();

            telegramClient.execute(EditMessageMedia.builder()
                    .chatId(chatId)
                    .messageId(messageId)
                    .media(media)
                    .replyMarkup(buildTeamKeyboard(team, pokemons))
                    .build());
        } catch (IOException | TelegramApiException e) {
            System.err.println("Impossibile aggiornare la card del team: " + e.getMessage());
        }
    }

    @Override
    public String description() {
        return "Modifica il tuo team";
    }
}