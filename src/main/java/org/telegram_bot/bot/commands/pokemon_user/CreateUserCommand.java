package org.telegram_bot.bot.commands.pokemon_user;

import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram_bot.bot.commands.base.Command;
import org.telegram_bot.bot.helpers.BotHelper;
import org.telegram_bot.database.Database;
import org.telegram_bot.database.User;

import java.sql.SQLException;

public class CreateUserCommand extends Command {

    public CreateUserCommand() {
        super("/createuser", true);
    }

    @Override
    public void run(TelegramClient telegramClient, Update update, String[] args) throws TelegramApiException {
        BotHelper botHelper = new BotHelper(telegramClient, update.getMessage().getChatId());
        Database db = Database.getInstance();

//        try {
//            long user_id = update.getMessage().getFrom().getId();
//
//            if(!db.existUser(user_id)) {
//                String username = update.getMessage().getFrom().getUserName();
//                if (username == null || username.isBlank()) {
//                    username = update.getMessage().getFrom().getFirstName();
//                }
//                db.addNewUser(new User(user_id, username, false));
//                botHelper.sendMessage("Nuovo utente creato!\nPer modificare le tue info /edituser");
//                botHelper.sendMessage("Prima di poter avviare delle battaglie, creati un team! /editteam");
//            }
//            else {
//                botHelper.sendMessage("Utente già esistente");
//            }
//        } catch (SQLException e) {
//            System.err.println("Errore durante la creazione dell'utente: " + e);
//            botHelper.sendMessage("Errore nella creazione dell'utente. Si prega di riprovare più tardi.");
//        }
    }

    @Override
    public String description() {
        return "Crea un nuovo utente per gestire il tuo team e le battaglie";
    }
}
