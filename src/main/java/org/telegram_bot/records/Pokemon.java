package org.telegram_bot.records;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

public record Pokemon(int id, String name, List<Types> types, Sprites sprites) {
}
