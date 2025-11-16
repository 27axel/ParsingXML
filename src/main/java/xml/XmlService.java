package xml;

import db.Database;
import db.generator.SqlGenerator;
import java.util.List;
import java.util.Map;

public class XmlService {

    private final XmlProcessor xmlProcessor;
    private final SqlGenerator sqlGenerator;
    private final Database database;

    public XmlService(XmlProcessor xmlProcessor, Database database, SqlGenerator sqlGenerator) {
        this.xmlProcessor = xmlProcessor;
        this.sqlGenerator = sqlGenerator;
        this.database = database;
    }

    public List<String> getTableNames() {
        return xmlProcessor.extractTableNames();
    }

    public String getTableDDL(String tableName) {
        List<String> fields = getColumnNames(tableName);
        if (fields.isEmpty()) {
            return "Такой таблицы не существует";
        }
        return sqlGenerator.createTableDDL(tableName, fields);
    }

    public void update() {
        for (String table : xmlProcessor.getSchemaDb().keySet()) {
            update(table);
        }
    }

    public void update(String tableName) {
        List<String> actualFields = xmlProcessor.extractFields(tableName);
        validateStructure(tableName, actualFields);
        List<Map<String, String>> rows = xmlProcessor.extractRows(tableName);

        for (Map<String, String> row : rows) {
            String sql = sqlGenerator.upsert(tableName, row);
            database.execute(sql, row);
        }
    }

    public List<String> getColumnNames(String tableName) {
        return xmlProcessor.extractFields(tableName);
    }

    public void createTable(String sql) {
        database.execute(sql);
    }

    private void validateStructure(String tableName, List<String> actualFields) {
        List<String> expected = xmlProcessor.getSchemaDb().get(tableName);
        if (expected == null) {
            throw new IllegalArgumentException("Неизвестная таблица: " + tableName);
        }

        if (!expected.equals(actualFields)) {
            throw new IllegalArgumentException("Структура изменилась!");
        }
    }

}
