package xml;

import groovy.xml.slurpersupport.GPathResult;
import groovy.xml.slurpersupport.NodeChild;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class XmlExtractor {

    public List<Map<String,String>> extractRows(String tableName, GPathResult root) {
        GPathResult shop = (GPathResult) root.getProperty("shop");
        GPathResult table = (GPathResult) shop.getProperty(tableName);
        List<Map<String,String>> list = new ArrayList<>();

        for (Object child : table.children()) {
            NodeChild record = (NodeChild) child;
            Map<String,String> row = new LinkedHashMap<>();

            record.attributes().forEach((k, v) -> row.put(k.toString(), v.toString()));

            for (Object node : record.children()) {
                GPathResult n = (GPathResult) node;
                row.put(n.name(), n.text());
            }

            list.add(row);
        }

        return list;
    }

    public List<String> extractTableNames(GPathResult root) {
        List<String> tables = new ArrayList<>();

        GPathResult shop = (GPathResult) root.getProperty("shop");

        for (Object child : shop.children()) {
            GPathResult node = (GPathResult) child;
            if (!node.children().isEmpty()) {
                tables.add(node.name());
            }
        }

        return tables;
    }

    public List<String> extractFields(String tableName, GPathResult root) {
        GPathResult shop = (GPathResult) root.getProperty("shop");
        GPathResult table = (GPathResult) shop.getProperty(tableName);
        Set<String> fields = new HashSet<>();

        for (Object child : table.children()) {
            NodeChild record = (NodeChild) child;
            record.attributes().forEach((k, v) -> fields.add(String.valueOf(k)));

            for (Object field : record.children()) {
                GPathResult node = (GPathResult) field;
                fields.add(node.name());
            }
        }

        return new ArrayList<>(fields);
    }

    public Map<String, List<String>> extractSchema(GPathResult root) {
        Map<String, List<String>> schema = new HashMap<>();

        for (String table : extractTableNames(root)) {
            schema.put(table, extractFields(table, root));
        }

        return schema;
    }

}
