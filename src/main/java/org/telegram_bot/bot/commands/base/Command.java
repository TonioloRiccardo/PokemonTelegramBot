package org.telegram_bot.bot.commands.base;

import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.List;

public abstract class Command {
    public final String commandPhrase;
    public final boolean canBeCalled;

    public Command(String commandPhrase, boolean canBeCalled) {
        this.commandPhrase = commandPhrase;
        this.canBeCalled = canBeCalled;
    }

    public abstract void run(TelegramClient telegramClient, Update update, String[] args) throws TelegramApiException;

    public void runCallback(TelegramClient telegramClient, Update update, String callbackCommand) throws TelegramApiException {}

    public void runPending(TelegramClient telegramClient, Update update, String action, String[] args) throws TelegramApiException {}

    public abstract String description();

    // Di default un comando non ha parametri; chi ne ha fa l'override
    public List<CommandParam> params() {
        return List.of();
    }

    // Formattazione UNICA per tutti i comandi
    public final String help() {
        StringBuilder sb = new StringBuilder(commandPhrase);

        // Prima riga: firma del comando (es. "/help [comando]" o "/info <pokemon>")
        for (CommandParam param : params()) {
            String wrapper = param.required() ? "<" + param.name() + ">" : "[" + param.name() + "]";
            sb.append(" ").append(wrapper);
        }

        // Seconda riga: descrizione
        sb.append("\n  ").append(description());

        // Righe successive: dettaglio dei parametri
        for (CommandParam param : params()) {
            String status = param.required() ? "obbligatorio" : "opzionale";
            sb.append("\n    • ")
                    .append(param.name())
                    .append(" (").append(status).append("): ")
                    .append(param.description());
        }

        return sb.toString();
    }

    public String inlineMarkupCallback(String callback) {
        return commandPhrase + " " + callback;
    }

}
