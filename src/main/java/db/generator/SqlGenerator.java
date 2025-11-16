package db.generator;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SqlGenerator {

    public String createTableDDL(String tableName, List<String> fields) {
        String columns = fields.stream()
                .map(field -> {
                    String f = "\"" + field + "\"";

                    if (field.equals("id")) {
                        return f + " TEXT PRIMARY KEY NOT NULL";
                    }
                    if (field.equals("vendorCode")) {
                        return f + " TEXT UNIQUE NULL";
                    }
                    return f + " TEXT";
                })
                .collect(Collectors.joining(",\n"));

        return "CREATE TABLE IF NOT EXISTS \"" + tableName + "\" (\n" + columns + "\n);";
    }

    public String upsert(String tableName, Map<String, String> row) {
        String key = row.containsKey("vendorCode") ? "vendorCode" : "id";

        String columns = row.keySet().stream()
                .map(k -> "\"" + k + "\"")
                .collect(Collectors.joining(", "));

        String values = row.values().stream()
                .map(k -> "?")
                .collect(Collectors.joining(", "));

        String updates = row.keySet().stream()
                .filter(k -> !k.equals(key))
                .map(k -> "\"" + k + "\" = EXCLUDED.\"" + k + "\"")
                .collect(Collectors.joining(", "));

        return  "INSERT INTO \"" + tableName + "\" (" + columns + ") VALUES (" + values + ")\n" +
                "ON CONFLICT (\"" + key + "\")" + (updates.isEmpty() ? " DO NOTHING;" : " DO UPDATE SET " + updates + ";");
    }

}
