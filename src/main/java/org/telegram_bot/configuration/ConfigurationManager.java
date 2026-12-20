package org.telegram_bot.configuration;

import io.github.cdimascio.dotenv.Dotenv;

/**
 * Singleton responsabile del caricamento centralizzato delle configurazioni
 * dal file .env (con fallback automatico alle variabili d'ambiente di sistema).
 */
public final class ConfigurationManager {

    private static volatile ConfigurationManager instance;

    private final String botToken;
    private final String botUsername;

    // Costruttore privato: impedisce istanziazioni esterne con 'new'
    private ConfigurationManager() {
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing() // Utile in produzione se si usano env vars di sistema
                .load();

        this.botToken = dotenv.get("BOT_TOKEN");
        this.botUsername = dotenv.get("BOT_USERNAME");

        // Controllo Fail-Fast: blocca subito l'avvio se manca il token
        if (this.botToken == null || this.botToken.isBlank()) {
            throw new IllegalStateException(
                    "ERRORE CRITICO: BOT_TOKEN non trovato o vuoto nel file .env!"
            );
        }
    }

    // Punto di accesso globale (Double-Checked Locking)
    public static ConfigurationManager getInstance() {
        if (instance == null) {
            synchronized (ConfigurationManager.class) {
                if (instance == null) {
                    instance = new ConfigurationManager();
                }
            }
        }
        return instance;
    }

    public String getBotToken() {
        return botToken;
    }

    public String getBotUsername() {
        return (botUsername != null && !botUsername.isBlank()) ? botUsername : "TelegramBot";
    }
}
