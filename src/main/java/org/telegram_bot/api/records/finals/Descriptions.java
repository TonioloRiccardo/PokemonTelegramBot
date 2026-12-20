package org.telegram_bot.api.records.finals;

import org.telegram_bot.api.records.response.SpeciesResponse.FlavorTextEntry;

import java.util.List;
import java.util.Random;

public record Descriptions(List<String> descriptions) {
    public String getFirstDescription() {
        return descriptions.getFirst();
    }

    public String getRandomDescription() {
        int r = new Random().nextInt(0, descriptions.size());
        return descriptions.get(r);
    }
}
