package org.telegram_bot.api.records.response.SpeciesResponse;

import java.util.List;

public record SpeciesResponse(Generation generation, List<FlavorTextEntry> flavor_text_entries) {
    public List<String> getItalianDescriptions() {
        return flavor_text_entries.stream()
                .filter(entry -> entry.language().name().equals("it"))
                .map(FlavorTextEntry::flavor_text)
                .toList();
    }
}
