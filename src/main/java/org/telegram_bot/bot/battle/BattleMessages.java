package org.telegram_bot.bot.battle;

import org.apache.commons.lang3.StringUtils;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageCaption;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageMedia;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageReplyMarkup;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaPhoto;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram_bot.bot.helpers.BattleImageGenerator;
import org.telegram_bot.bot.utils.LoggerBot;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

public class BattleMessages {
    public static final String SELECT_SELECT_MOVES = "select_select_moves";
    public static final String SELECT_CHANGE_POKEMON = "select_change_pokemon";

    public static final String CHANGE_POKEMON = "change_pokemon";
    public static final String BACK_TO_DEFAULT = "back_to_default";

    public static final String BACK_TO_POKEMON_SELECTION = "back_to_pokemon_selection";
    public static final String CONFIRM_CHANGE_POKEMON = "confirm_change_pokemon";


    public static void createBattleMessage(TelegramClient telegramClient, BattleSession session) throws TelegramApiException {
        BufferedImage imgPlayer1 = BattleImageGenerator.renderBattle(session, session.player1);
        BufferedImage imgPlayer2 = BattleImageGenerator.renderBattle(session, session.player2);

        try {
            ByteArrayOutputStream os1 = new ByteArrayOutputStream();
            ByteArrayOutputStream os2 = new ByteArrayOutputStream();
            ImageIO.write(imgPlayer1, "png", os1);
            ImageIO.write(imgPlayer2, "png", os2);

            SendPhoto messageUser1 = SendPhoto.builder()
                    .chatId(session.player1.getUserId())
                    .photo(new InputFile(new ByteArrayInputStream(os1.toByteArray()), "battle.png"))
                    .caption("Sfida! " + session.player1.getUsername() + " vs " + session.player2.getUsername())
                    .replyMarkup(defaultTurnKeyboard())
                    .build();

            SendPhoto messageUser2 = SendPhoto.builder()
                    .chatId(session.player2.getUserId())
                    .photo(new InputFile(new ByteArrayInputStream(os2.toByteArray()), "battle.png"))
                    .caption("Sfida! " + session.player2.getUsername() + " vs " + session.player1.getUsername())
                    .replyMarkup(defaultTurnKeyboard())
                    .build();

            session.setMessageId1(telegramClient.execute(messageUser1).getMessageId());
            session.setMessageId2(telegramClient.execute(messageUser2).getMessageId());

        } catch (IOException e) {
            LoggerBot.error("Impossibile inviare l'immagine", e);
        }
    }

    private static InlineKeyboardMarkup defaultTurnKeyboard() {
        InlineKeyboardMarkup.InlineKeyboardMarkupBuilder kb = InlineKeyboardMarkup.builder();

        kb.keyboardRow(new InlineKeyboardRow(
                InlineKeyboardButton.builder()
                        .text("Usa una mossa")
                        .callbackData(inlineMarkupCallback(SELECT_SELECT_MOVES))
                        .build()
        ));
        kb.keyboardRow(new InlineKeyboardRow(
                InlineKeyboardButton.builder()
                        .text("Cambia Pokemon")
                        .callbackData(inlineMarkupCallback(SELECT_CHANGE_POKEMON))
                        .build()
        ));

        return kb.build();
    }

    public static void selectChangePokemon(TelegramClient telegramClient, BattleSession session, long userId, Integer messageId) throws TelegramApiException {
        EditMessageReplyMarkup message = EditMessageReplyMarkup.builder()
                .chatId(userId)
                .messageId(messageId)
                .replyMarkup(changePokemonKeyboard(session.getCurrentPokemonTeam(userId)))
                .build();

        telegramClient.execute(message);
    }

    private static InlineKeyboardMarkup changePokemonKeyboard(List<PokemonBattle> pokemons) {
        InlineKeyboardMarkup.InlineKeyboardMarkupBuilder kb = InlineKeyboardMarkup.builder();

        for(int i = 0; i < 6; i++) {
            PokemonBattle pokemon = pokemons.get(i);

            String label = "Vuoto";
            if (pokemon != null) {
                String emojis = pokemon.getTypesEmojis();
                label = emojis + " " + StringUtils.capitalize(pokemon.getName());
            }

            kb.keyboardRow(new InlineKeyboardRow(
                    InlineKeyboardButton.builder()
                            .text(label)
                            .callbackData(inlineMarkupCallback(CHANGE_POKEMON + ":" + i))
                            .build()
            ));
        }

        kb.keyboardRow(new InlineKeyboardRow(
                InlineKeyboardButton.builder()
                        .text("<< Indietro ")
                        .callbackData(inlineMarkupCallback(BACK_TO_DEFAULT))
                        .build()
        ));
        return kb.build();
    }

    public static void backToDefault(TelegramClient telegramClient, BattleSession session, long userId, Integer messageId) throws TelegramApiException {
        String caption = "Sfida! " + session.getCurrentUser(userId).getUsername() + " vs " + session.getOtherUser(userId).getUsername();

        EditMessageCaption message = EditMessageCaption.builder()
                .chatId(userId)
                .messageId(messageId)
                .caption(caption)
                .replyMarkup(defaultTurnKeyboard())
                .build();

        telegramClient.execute(message);
    }

    private static InlineKeyboardMarkup confirmChangePokemonKeyboard(int position) {
        InlineKeyboardMarkup.InlineKeyboardMarkupBuilder kb = InlineKeyboardMarkup.builder();

        kb.keyboardRow(new InlineKeyboardRow(
                InlineKeyboardButton.builder()
                        .text("✅ Conferma")
                        .callbackData(inlineMarkupCallback(CONFIRM_CHANGE_POKEMON + ":" + position))
                        .build()
        ));

        kb.keyboardRow(new InlineKeyboardRow(
                InlineKeyboardButton.builder()
                        .text("❌ Annulla ")
                        .callbackData(inlineMarkupCallback(BACK_TO_POKEMON_SELECTION))
                        .build()
        ));
        return kb.build();
    }

    public static void confirmChangePokemon(TelegramClient telegramClient, BattleSession session, long userId, Integer messageId, int position) throws TelegramApiException {
        List<PokemonBattle> pokemons = session.getCurrentPokemonTeam(userId);
        PokemonBattle activePokemon = session.getCurrentActivePokemon(userId);
        PokemonBattle newPokemon = pokemons.get(position);

        EditMessageCaption message = EditMessageCaption.builder()
                .chatId(userId)
                .messageId(messageId)
                .caption("Sostituire " + activePokemon.getName() + " con " + newPokemon.getName() + "?")
                .replyMarkup(confirmChangePokemonKeyboard(position))
                .build();

        telegramClient.execute(message);
    }

    public static void backToDefaultAndUpdateImage(TelegramClient telegramClient, BattleSession session, long userId, Integer messageId) throws TelegramApiException {
        BufferedImage imgPlayer = BattleImageGenerator.renderBattle(session, session.getCurrentUser(userId));

        try {
            ByteArrayOutputStream os1 = new ByteArrayOutputStream();
            ImageIO.write(imgPlayer, "png", os1);

            EditMessageMedia message = EditMessageMedia.builder()
                    .chatId(userId)
                    .messageId(messageId)
                    .media(new InputMediaPhoto(new ByteArrayInputStream(os1.toByteArray()), "battle.png"))
                    .replyMarkup(defaultTurnKeyboard())
                    .build();

            telegramClient.execute(message);
        }catch (IOException e){
            LoggerBot.error("Impossibile creare l'immagine", e);
        }
    }

    private static String inlineMarkupCallback(String callback) {
        return "/battle" + " " + callback;
    }
}
