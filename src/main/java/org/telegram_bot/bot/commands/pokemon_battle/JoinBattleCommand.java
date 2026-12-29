package org.telegram_bot.bot.commands.pokemon_battle;

import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram_bot.api.records.finals.Pokemon;
import org.telegram_bot.bot.commands.base.Command;
import org.telegram_bot.bot.commands.base.CommandsManager;
import org.telegram_bot.bot.helpers.BattleImageGenerator;
import org.telegram_bot.bot.helpers.BotHelper;
import org.telegram_bot.bot.utils.LoggerBot;
import org.telegram_bot.database.Database;
import org.telegram_bot.database.User;
import org.telegram_bot.database.utils.LoggerDb;

import java.awt.image.BufferedImage;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

public class JoinBattleCommand extends Command {

    public JoinBattleCommand() {
        super("/joinbattle");
    }

    private static final String WAITING_PLAYERS = "waiting_players";

    private Queue<Long> onlinePlayers = new ConcurrentLinkedQueue<>();

    @Override
    public void run(TelegramClient telegramClient, Update update, String[] args) throws TelegramApiException {
        Database db = Database.getInstance();
        long userId = update.getMessage().getFrom().getId();
        long chatId = update.getMessage().getChatId();

        User user1;
        try {
            user1 = db.getUser(userId);
        } catch (SQLException e) {
            LoggerDb.error("Errore durante il recupero dell'utente per le battaglie", e);
            BotHelper.sendMessage("Errore durante il recupero dell'utente per le battaglie. Si prega di riprovare più tardi", telegramClient, chatId);
            return;
        }

        if(onlinePlayers.peek() == null) {
            onlinePlayers.offer(userId);
            BotHelper.sendMessage("Connessione in corso... (/exit per interrompere)", telegramClient, user1.getUserId());
            LoggerBot.info(user1, "Tentata connessione alle battaglie");
            CommandsManager.addPendingCommands(user1.getUserId(), commandPhrase, WAITING_PLAYERS);
        }
        else if(!onlinePlayers.peek().equals(userId)) {
            long secondUser = onlinePlayers.poll();
            User user2;
            try {
                user2 = Database.getInstance().getUser(secondUser);
            } catch (SQLException e) {
                LoggerDb.error("Errore durante la connessione", e);
                BotHelper.sendMessage("Errore durante la connessione. Si prega di riprovare più tardi", telegramClient, chatId);
                return;
            }

            CommandsManager.removePendingCommands(user2.getUserId());
            LoggerBot.info(user1, "Connesso con " + user2.getUsername());

            BotHelper.sendMessage("Player1 - Connesso con " + user2.getUsername(), telegramClient, user1.getUserId());
            BotHelper.sendMessage("Player2 - Connesso con " + user1.getUsername(), telegramClient, user2.getUserId());

            BattleSession session = BattleManager.getInstance().startBattle(user1, user2);

            BufferedImage imgPlayer1 = BattleImageGenerator.renderBattle(session, user1);
            BufferedImage imgPlayer2 = BattleImageGenerator.renderBattle(session, user2);

            BotHelper.sendImageFromBuffered(imgPlayer1, telegramClient, user1.getUserId());
            BotHelper.sendImageFromBuffered(imgPlayer2, telegramClient, user2.getUserId());
        }
    }

    @Override
    public void runPending(TelegramClient telegramClient, Update update, String action, String[] args) throws TelegramApiException {
        long userId = update.getMessage().getFrom().getId();

        switch (action) {
            case WAITING_PLAYERS -> {
                if(args.length >= 1 && args[0].equals("/exit")) {
                    onlinePlayers.remove(userId);
                    BotHelper.sendMessage("Connessione interrotta", telegramClient, userId);
                    return;
                }
                BotHelper.sendMessage("Connessione ancora in corso. /exit per uscire", telegramClient, userId);
                CommandsManager.addPendingCommands(userId, commandPhrase, WAITING_PLAYERS);
            }
        }
    }

    @Override
    public String description() {
        return "Unisciti ad una battaglia";
    }
}
