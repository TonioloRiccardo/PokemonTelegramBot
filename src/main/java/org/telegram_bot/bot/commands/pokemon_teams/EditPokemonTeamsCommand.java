package org.telegram_bot.bot.commands.pokemon_teams;

import org.apache.commons.lang3.StringUtils;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageMedia;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageReplyMarkup;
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
import org.telegram_bot.api.utils.LoggerApi;
import org.telegram_bot.bot.commands.base.Command;
import org.telegram_bot.bot.commands.base.CommandParam;
import org.telegram_bot.bot.commands.base.CommandsManager;
import org.telegram_bot.bot.helpers.BotHelper;
import org.telegram_bot.bot.helpers.TeamImageGenerator;
import org.telegram_bot.database.Database;
import org.telegram_bot.database.TeamSlot;
import org.telegram_bot.database.User;
import org.telegram_bot.database.utils.LoggerDb;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class EditPokemonTeamsCommand extends Command {
    public EditPokemonTeamsCommand() {
        super("/editteam", true);
    }

    private static final String OPEN_EDIT_POKEMON = "open_edit_pokemon";
    private static final String EDIT_POKEMON = "edit_pokemon";
    private static final String EMPTY_POKEMON = "empty_pokemon";
    private static final String TO_SLOT = "to_slot";
    private static final String BACK_TO_TEAM = "back_to_team";


    @Override
    public void run(TelegramClient telegramClient, Update update, String[] args) throws TelegramApiException {
        Database db = Database.getInstance();
        long userId = update.getMessage().getFrom().getId();
        long chatId = update.getMessage().getChatId();

        User user;
        try {
            user = db.getUser(userId);
        } catch (SQLException e) {
            LoggerDb.error("Errore durante il recupero dell'utente per il team", e);
            BotHelper.sendMessage("Errore durante il recupero dell'utente per il team. Si prega di riprovare più tardi", telegramClient, chatId);
            return;
        }

        String trainerName = user.getUsername();
        BotHelper botHelper = new BotHelper(telegramClient, chatId);


        ArrayList<TeamSlot> team;
        try {
            team = db.getUserPersonalTeam(userId);
            if (team.size() < 6) {
                team = db.addNewPersonalTeam(userId);
                botHelper.sendMessage("Team creato con successo!");
            }
        } catch (SQLException e) {
            LoggerDb.error("Errore durante la richiesta del team personale", e);
            botHelper.sendMessage("Errore durante la richiesta del team personale. Riprova più tardi.");
            return;
        }

        List<Pokemon> pokemons;

        if(args.length > 0 && args[0].equals("random")) {
            pokemons = PokemonAPI.getInstance().getPokemonsParallelRandom();
            team = new ArrayList<>();
            for (int i = 0; i < 6; i++) {
                Pokemon pokemon = pokemons.get(i);
                team.add(new TeamSlot(userId, i + 1, pokemon.id(), pokemon.name()));
                try {
                    db.updateTeamSlot(userId, i+1, pokemon.id(), pokemon.name());
                } catch (SQLException e) {
                    LoggerDb.error("Errore durante la creazione random del team personale", e);
                }
            }
        }
        else {
            // Scarica/recupera dalla cache i Pokémon una sola volta per immagine + tastiera
            pokemons = PokemonAPI.getInstance().getPokemonsParallel(team);
        }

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
        long userId = update.getCallbackQuery().getFrom().getId();

        User user = null;
        try {
            user = Database.getInstance().getUser(userId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        String trainerName = user.getUsername();
        String[] parts = callbackCommand.split(":");

        switch (parts[0]) {
            case OPEN_EDIT_POKEMON -> {
                if(parts.length != 2) return;

                int slotPos = Integer.parseInt(parts[1]);

                try {
                    ArrayList<TeamSlot> team = Database.getInstance().getUserPersonalTeam(userId);
                    TeamSlot slot = team.get(slotPos - 1);

                    Pokemon pokemon = null;
                    if(slot.pokemon_id() != -1) {
                        try {
                            pokemon = PokemonAPI.getInstance().getPokemonByName(String.valueOf(slot.pokemon_id()));
                        } catch (URISyntaxException | InterruptedException | IOException | ExecutionException e) {
                            BotHelper.sendMessage("Il pokemon non esiste", telegramClient, chatId);
                            LoggerApi.error("Il pokemon richiesto non esiste", e);
                        }
                    }

                    updateSinglePokemonMessage(telegramClient, chatId, messageId, trainerName, slotPos, pokemon);

                } catch (SQLException e) {
                    BotHelper.sendMessage("Errore con il salvataggio del pokemon", telegramClient, chatId);
                    LoggerDb.error("Errore con il salvataggio del pokemon", e);
                }
            }

            case BACK_TO_TEAM -> {
                try {
                    ArrayList<TeamSlot> updatedTeam = Database.getInstance().getUserPersonalTeam(userId);
                    updateTeamMessage(telegramClient, chatId, messageId, trainerName, updatedTeam);
                } catch (SQLException e) {
                    BotHelper.sendMessage("Errore durante la richiesta del team personale. Riprova più tardi.", telegramClient, chatId);
                    LoggerDb.error("Errore durante la richiesta del team personale", e);
                }
            }

            case EDIT_POKEMON -> {
                if(parts.length != 2) return;

                int slotPosition = Integer.parseInt(parts[1]);
                BotHelper.sendMessage("Inserisci il nome o ID del pokemon per lo slot " + slotPosition + ":", telegramClient, chatId);

                // Salviamo anche il messageId nella stringa action: "edit_pokemon:3:142"
                String pendingAction = callbackCommand + ":" + messageId;
                CommandsManager.addPendingCommands(chatId, commandPhrase, pendingAction);
            }

            case EMPTY_POKEMON -> {
                if(parts.length != 2) return;

                try {
                    Database db = Database.getInstance();
                    int slotPosition = Integer.parseInt(parts[1]);

                    db.updateTeamSlot(userId, slotPosition, -1, "VUOTO");

                    updateSinglePokemonMessage(telegramClient, chatId, messageId, trainerName, slotPosition, null);

                    BotHelper.sendMessage("✅ Slot " + slotPosition + " liberato!", telegramClient, chatId);
                } catch (SQLException e) {
                    BotHelper.sendMessage("Errore con il salvataggio del pokemon", telegramClient, chatId);
                    LoggerDb.error("Errore con il salvataggio del pokemon", e);
                }
            }

            case TO_SLOT -> {
                if(parts.length != 2) return;

                int slotPosition = Integer.parseInt(parts[1]);
                if(slotPosition < 1 || slotPosition > 6) return;

                try {
                    ArrayList<TeamSlot> team = Database.getInstance().getUserPersonalTeam(userId);
                    TeamSlot slot = team.get(slotPosition - 1);

                    Pokemon pokemon = null;
                    if(slot.pokemon_id() != -1) {
                        try {
                            pokemon = PokemonAPI.getInstance().getPokemonByName(String.valueOf(slot.pokemon_id()));
                        } catch (URISyntaxException | InterruptedException | IOException | ExecutionException e) {
                            BotHelper.sendMessage("Il pokemon non esiste", telegramClient, chatId);
                            LoggerApi.error("Il pokemon richiesto non esiste", e);
                        }
                    }

                    updateSinglePokemonMessage(telegramClient, chatId, messageId, trainerName, slotPosition, pokemon);
                } catch (SQLException e) {
                    BotHelper.sendMessage("Errore durante la richiesta del team personale. Riprova più tardi.", telegramClient, chatId);
                    LoggerDb.error("Errore durante la richiesta del team personale", e);
                }
            }
        }
    }

    @Override
    public void runPending(TelegramClient telegramClient, Update update, String action, String[] input) throws TelegramApiException {
        long chatId = update.getMessage().getChatId();
        long userId = update.getMessage().getFrom().getId();

        User user = null;
        try {
            user = Database.getInstance().getUser(userId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        String trainerName = user.getUsername();
        String[] parts = action.split(":");

        switch (parts[0]){

            case EDIT_POKEMON -> {
                int slotPosition = Integer.parseInt(parts[1]);
                int menuMessageId = Integer.parseInt(parts[2]);
                String name = input[0].trim().toLowerCase();

                try {
                    Database db = Database.getInstance();

                    if(name.equals("/empty")) {

                        db.updateTeamSlot(userId, slotPosition, -1, "VUOTO");
                        updateSinglePokemonMessage(telegramClient, chatId, menuMessageId, trainerName, slotPosition, null);

                        BotHelper.sendMessage("✅ Slot " + slotPosition + " liberato!", telegramClient, chatId);
                        return;
                    }

                    Pokemon pokemon = PokemonAPI.getInstance().getPokemonByName(name);
                    db.updateTeamSlot(userId, slotPosition, pokemon.id(), pokemon.name());

                    updateSinglePokemonMessage(telegramClient, chatId, menuMessageId, trainerName, slotPosition, pokemon);

                    BotHelper.sendMessage("✅ Slot " + slotPosition + " aggiornato con " + StringUtils.capitalize(pokemon.name()) + "!", telegramClient, chatId);
                } catch (RuntimeException | InterruptedException | URISyntaxException | IOException | ExecutionException e) {
                    BotHelper.sendMessage("Il pokemon non esiste", telegramClient, chatId);
                    LoggerApi.error("Il pokemon richiesto non esiste", e);
                } catch (SQLException e) {
                    BotHelper.sendMessage("Errore durante il salvataggio del pokemon. Riprova più tardi.", telegramClient, chatId);
                    LoggerDb.error("Errore durante il salvataggio del pokemon", e);
                }
            }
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
                            .callbackData(inlineMarkupCallback(OPEN_EDIT_POKEMON + ":" + slot.team_position()))
                            .build()
            ));
        }
        return kb.build();
    }

    private InlineKeyboardMarkup buildPokemonKeyboard(int slotPosition, Pokemon pokemon) {
        InlineKeyboardMarkup.InlineKeyboardMarkupBuilder kb = InlineKeyboardMarkup.builder();

        String label = "Vuoto";

        if (pokemon != null) {
            String emojis = pokemon.getTypesEmojis();
            label = emojis + " " + StringUtils.capitalize(pokemon.name());
        }


        kb.keyboardRow(new InlineKeyboardRow(
                InlineKeyboardButton.builder()
                        .text("\uD83D\uDD04 Cambia Pokémon")
                        .callbackData(inlineMarkupCallback(EDIT_POKEMON + ":" + slotPosition))
                        .build(),
                InlineKeyboardButton.builder()
                        .text("\uD83D\uDDD1\uFE0F Svuota Slot")
                        .callbackData(inlineMarkupCallback(EMPTY_POKEMON + ":" + slotPosition))
                        .build()
        ));

        kb.keyboardRow(new InlineKeyboardRow(
                InlineKeyboardButton.builder()
                        .text("⬅\uFE0F Slot prec.")
                        .callbackData(inlineMarkupCallback(TO_SLOT + ":" + (slotPosition - 1)))
                        .build(),
                InlineKeyboardButton.builder()
                        .text("Slot succ. ➡\uFE0F")
                        .callbackData(inlineMarkupCallback(TO_SLOT + ":" + (slotPosition + 1)))
                        .build()

        ));

        kb.keyboardRow(new InlineKeyboardRow(
                InlineKeyboardButton.builder()
                        .text("<< Back to Team")
                        .callbackData(inlineMarkupCallback(BACK_TO_TEAM))
                        .build()
        ));

        return kb.build();
    }

    private void updateTeamMessage(TelegramClient telegramClient, long chatId, int messageId, String trainerName, ArrayList<TeamSlot> team) throws TelegramApiException {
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
        } catch (IOException e) {
            System.err.println("Impossibile aggiornare la card del team: " + e.getMessage());
        }
    }

    private void updateSinglePokemonMessage(TelegramClient telegramClient, long chatId, int messageId, String trainerName, int slotPosition, Pokemon pokemon) throws TelegramApiException {
        try {

        byte[] pngBytes = TeamImageGenerator.generateSinglePokemonImage(slotPosition, pokemon);

        String caption = (pokemon == null)
                ? "Slot " + slotPosition + " — Vuoto"
                : "Slot " + slotPosition + " — " + StringUtils.capitalize(pokemon.name());

        InputMediaPhoto media = InputMediaPhoto.builder()
                .media(new ByteArrayInputStream(pngBytes), "pokemon.png")
                .caption(caption)
                .build();

        telegramClient.execute(EditMessageMedia.builder()
                .chatId(chatId)
                .messageId(messageId)
                .media(media)
                .replyMarkup(buildPokemonKeyboard(slotPosition, pokemon))
                .build());
        } catch (IOException e) {
            System.err.println("Impossibile aggiornare la card del team: " + e.getMessage());
        }
    }

    @Override
    public String description() {
        return "Modifica il tuo team";
    }

    @Override
    public List<CommandParam> params() {
        return List.of(
                new CommandParam("random", "genera un team random", false)
        );
    }
}