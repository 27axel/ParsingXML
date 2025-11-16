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
        String key;
        if (row.containsKey("vendorCode")) {
            key = "vendorCode";
        } else {
            key = "id";
        }

        String columns = row.keySet().stream()
                .map(k -> "\"" + k + "\"")
                .collect(Collectors.joining(", "));

        String values = row.values().stream()
                .map(v -> "'" + v.replace("'", "''") + "'")
                .collect(Collectors.joining(", "));

        String updates = row.keySet().stream()
                .filter(k -> !k.equals(key))
                .map(k -> "\"" + k + "\" = EXCLUDED.\"" + k + "\"")
                .collect(Collectors.joining(", "));
        String sql = "INSERT INTO \"" + tableName + "\" (" + columns + ") VALUES (" + values + ")\n" +
                "ON CONFLICT (\"" + key + "\")";
        if (updates.isEmpty()) {
            return sql + " DO NOTHING;";
        } else {
            return sql + " DO UPDATE SET " + updates + ";";
        }
    }

}
