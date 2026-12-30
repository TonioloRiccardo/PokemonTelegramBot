package org.telegram_bot.bot.commands.pokemon_battle;

import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram_bot.bot.battle.BattleManager;
import org.telegram_bot.bot.battle.BattleMessages;
import org.telegram_bot.bot.battle.BattleSession;
import org.telegram_bot.bot.battle.TurnResult;
import org.telegram_bot.bot.battle.battle_actions.ChangePokemonAction;
import org.telegram_bot.bot.commands.base.Command;
import org.telegram_bot.bot.commands.base.CommandsManager;
import org.telegram_bot.bot.helpers.BotHelper;
import org.telegram_bot.bot.utils.LoggerBot;

public class BattleCommand extends Command {

    public BattleCommand() {
        super("/battle", false);
    }

    public static final String IN_BATTLE = "in_battle";

    @Override
    public void run(TelegramClient telegramClient, Update update, String[] args) throws TelegramApiException {

    }

    @Override
    public void runPending(TelegramClient telegramClient, Update update, String action, String[] args) throws TelegramApiException {
        long userId = update.getMessage().getFrom().getId();
        if(action.equals(IN_BATTLE)) {
            BotHelper.sendMessage("Partita in corso. Comando ignorato", telegramClient, userId);
            CommandsManager.addPendingCommands(userId, commandPhrase, IN_BATTLE);
        }
    }

    @Override
    public void runCallback(TelegramClient telegramClient, Update update, String callbackCommand) throws TelegramApiException {
        long userId = update.getCallbackQuery().getFrom().getId();

        BattleSession session = BattleManager.getInstance().getBattle(userId);
        if(session == null){
            LoggerBot.error("Errore, battaglia non trovata", new Throwable());
            return;
        }

        Integer messageId = session.getCurrentMessageId(userId);

        String[] parts = callbackCommand.split(":");

        switch (parts[0]) {
            case BattleMessages.SELECT_SELECT_MOVES -> {

            }

            case BattleMessages.SELECT_CHANGE_POKEMON, BattleMessages.BACK_TO_POKEMON_SELECTION -> {
                BattleMessages.selectChangePokemon(telegramClient, session, userId, messageId);
            }

            case BattleMessages.CHANGE_POKEMON -> {
                if(parts.length < 2) return;
                BattleMessages.confirmChangePokemon(telegramClient, session, userId, messageId, Integer.parseInt(parts[1]));
            }

            case BattleMessages.CONFIRM_CHANGE_POKEMON -> {
                if(parts.length < 2) return;
                TurnResult result = session.submitAction(userId, new ChangePokemonAction(userId, session, Integer.parseInt(parts[1])));
                switch (result) {
                    case ALREADY_CHOSEN, WAITING_OPPONENT -> {
                        BattleMessages.backToDefaultAndUpdateImage(telegramClient, session, userId, messageId);
                    }
                    case TURN_COMPLETED ->  {
                        BattleMessages.backToDefaultAndUpdateImage(telegramClient, session, userId, messageId);
                        long otherUserId = session.getOtherUser(userId).getUserId();
                        BattleMessages.backToDefaultAndUpdateImage(telegramClient, session, otherUserId, session.getCurrentMessageId(otherUserId));
                    }
                }
            }

            case BattleMessages.BACK_TO_DEFAULT -> {
                BattleMessages.backToDefault(telegramClient, session, userId, messageId);
            }

        }
    }

    @Override
    public String description() {
        return "Gestisce la battaglia";
    }
}
