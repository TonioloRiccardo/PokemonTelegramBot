package org.telegram_bot.bot.commands.pokemon_user;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram_bot.bot.commands.base.Command;
import org.telegram_bot.bot.commands.base.CommandsManager;
import org.telegram_bot.bot.helpers.BotHelper;
import org.telegram_bot.database.Database;
import org.telegram_bot.database.User;

import java.sql.SQLException;

public class EditUserCommand extends Command {
    public EditUserCommand() {
        super("/edituser");
    }

//    private static final String EDIT_USERNAME = "edit_username";
    private static final String ENABLE_BATTLES = "enable_battles";

    @Override
    public void run(TelegramClient telegramClient, Update update, String[] args) throws TelegramApiException {
        long chatId = update.getMessage().getChatId();
        long userId = update.getMessage().getFrom().getId();

        Database db = Database.getInstance();
        User user;

        try {
            if(db.existUser(userId)) {
                user = db.getUser(userId);
            }
            else
            {
                BotHelper.sendMessage("L'utente non esiste. Usa /createuser per inizializzarlo", telegramClient, chatId);
                return;
            }
        } catch (SQLException e) {
            System.err.println("Errore durante il recupero dell'utente per la modifica: " + e);
            BotHelper.sendMessage("Errore durante il recupero dell'utente per la modifica. Si prega di riprovare più tardi", telegramClient, chatId);
            return;
        }

        InlineKeyboardMarkup keyboard = InlineKeyboardMarkup.builder()
                .keyboardRow(new InlineKeyboardRow(
//                        InlineKeyboardButton.builder().text("Modifica nome di battaglia").callbackData(inlineMarkupCallback(EDIT_USERNAME)).build(),
                        InlineKeyboardButton.builder().
                            text(
                                (user.areBattlesEnabled() ? "Disabilita" : "Abilita") + " Battaglie"
                            ).callbackData(inlineMarkupCallback(ENABLE_BATTLES)).build()
                )).build();

        SendMessage sendMessage = SendMessage.builder()
                .chatId(update.getMessage().getChatId())
                .text(
                        "Modifica utente: \n\n" +
                        "Username = " + user.getUsername() + "\n" +
                        "Battaglie abilitate = " + (user.areBattlesEnabled() ? "✅" : "❌")
                )
                .replyMarkup(keyboard)
                .build();

        telegramClient.execute(sendMessage);
    }

    @Override
    public void runCallback(TelegramClient telegramClient, Update update, String action) throws TelegramApiException {
        long chatId = update.getCallbackQuery().getMessage().getChatId();
        BotHelper botHelper = new BotHelper(telegramClient, chatId);

        User user;
        try {
            user = Database.getInstance().getUser(update.getCallbackQuery().getFrom().getId());
        } catch (SQLException e) {
            System.err.println("Errore durante il recupero dell'utente per la modifica: " + e);
            botHelper.sendMessage("Errore durante il recupero dell'utente per la modifica. Si prega di riprovare più tardi");
            return;
        }

        switch (action) {
//            case EDIT_USERNAME -> {
//                botHelper.sendMessage("Scrivi il nuovo nome di battaglia:");
//                CommandsManager.addPendingCommands(chatId, commandPhrase, EDIT_USERNAME);
//            }
            case ENABLE_BATTLES -> {
                try {
                    Database.getInstance().setBattlesEnabled(user.getUserId(), !user.areBattlesEnabled());
                    botHelper.sendMessage("Battaglie " + (user.areBattlesEnabled() ? "disabilitate!" : "abilitate!"));
                } catch (SQLException e) {
                    System.err.println("Errore durante la modifica dello stato di attivazione delle battaglie: " + e);
                    botHelper.sendMessage("Errore durante la modifica dello stato di attivazione delle battaglie. Si prega di riprovare più tardi");
                }
            }
        }
    }

    @Override
    public void runPending(TelegramClient telegramClient, Update update, String action, String[] input) throws TelegramApiException {
        long chatId = update.getMessage().getChatId();
        String fullText = String.join(" ", input); // utile se il nome ha spazi

        switch (action) {
//            case EDIT_USERNAME -> {
//                BotHelper.sendMessage("Nome aggiornato a: " + fullText, telegramClient, chatId);
//            }
        }
    }

    @Override
    public String description() {
        return "Modifica le impostazioni dell'utente";
    }
}
