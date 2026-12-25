package org.telegram_bot.api.records.finals;

public enum ElementType {
    NORMAL("Normale", "⚪"),
    FIRE("Fuoco", "🔥"),
    WATER("Acqua", "💧"),
    ELECTRIC("Elettro", "⚡"),
    GRASS("Erba", "🌿"),
    ICE("Ghiaccio", "❄️"),
    FIGHTING("Lotta", "🥊"),
    POISON("Veleno", "☠️"),
    GROUND("Terra", "🏜️"),
    FLYING("Volante", "🪶"),
    PSYCHIC("Psico", "🔮"),
    BUG("Coleottero", "🐛"),
    ROCK("Roccia", "🪨"),
    GHOST("Spettro", "👻"),
    DRAGON("Drago", "🐉"),
    DARK("Buio", "🌑"),
    STEEL("Acciaio", "⚙️"),
    FAIRY("Folletto", "🧚");

    private final String italianName;
    private final String emoji;

    ElementType(String italianName, String emoji) {
        this.italianName = italianName;
        this.emoji = emoji;
    }

    public String getItalianName() {
        return italianName;
    }

    public String getEmoji() {
        return emoji;
    }

    public String getDisplayName() {
        return emoji + " " + italianName;
    }

    public static ElementType fromItalianName(String name) throws IllegalArgumentException {
        for (ElementType type : values()) {
            if (type.italianName.equalsIgnoreCase(name.trim())) {
                return type;
            }
        }
        throw new IllegalArgumentException("Tipo Pokémon non trovato: " + name);
    }
}