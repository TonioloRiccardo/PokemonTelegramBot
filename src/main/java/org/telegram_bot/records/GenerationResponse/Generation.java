package org.telegram_bot.records.GenerationResponse;

public record Generation(int id) {
    @Override
    public String toString() {
        return "Gen " + id;
    }
}
