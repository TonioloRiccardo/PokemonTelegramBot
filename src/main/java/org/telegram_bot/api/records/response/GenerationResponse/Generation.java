package org.telegram_bot.api.records.response.GenerationResponse;

public record Generation(int id) {
    @Override
    public String toString() {
        return "Gen " + id;
    }
}
