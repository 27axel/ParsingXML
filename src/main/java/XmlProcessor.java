import groovy.xml.XmlSlurper;
import groovy.xml.slurpersupport.GPathResult;
import groovy.xml.slurpersupport.NodeChild;
import org.xml.sax.InputSource;
import org.xml.sax.helpers.DefaultHandler;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class XmlProcessor {

    private final GPathResult root;
    private final Map<String, List<String>> schemaDb;

    public XmlProcessor(String url) {
        this.root = parse(url);
        schemaDb = initSchema();
    }

    public List<Map<String,String>> extractRows(String tableName) {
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

    public List<String> extractTableNames() {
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

    public List<String> extractFields(String tableName) {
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

    private GPathResult parse(String url) {
        try {
            String xml = loadRawXml(url);

            if (!isValidXml(xml)) {
                xml = fixXml(xml);
            }
            if (!isValidXml(xml)) {
                System.out.println(xml);
                throw new RuntimeException("XML поврежден");
            }

            XmlSlurper slurper = new XmlSlurper(false, false);
            slurper.setFeature("http://apache.org/xml/features/disallow-doctype-decl", false);
            slurper.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);

            return slurper.parseText(xml);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка обработки", e);
        }
    }

    private String loadRawXml(String urlString) throws Exception {
        URL url = new URL(urlString);
        URLConnection connection = url.openConnection();
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(15000);

        StringBuilder xml = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                xml.append(line);
            }
        }

        return xml.toString();
    }

    private boolean isValidXml(String xml) {
        if (xml == null || xml.isEmpty()) return false;

        if (!xml.contains("<yml_catalog") || !xml.contains("</yml_catalog")) return false;

        return true;
    }

    private String fixXml(String xml) {
        int lastOfferClose = xml.lastIndexOf("</offer>");
        if (lastOfferClose > 0) {
            xml = xml.substring(0, lastOfferClose + "</offer>".length());
        }

        if (!xml.contains("</offers>")) {
            xml += "</offers>";
        }
        if (!xml.contains("</shop>")) {
            xml += "</shop>";
        }
        if (!xml.contains("</yml_catalog>")) {
            xml += "</yml_catalog>";
        }

        return xml;
    }

    private Map<String, List<String>> initSchema() {
        Map<String, List<String>> schema = new HashMap<>();

        for (String table : extractTableNames()) {
            schema.put(table, extractFields(table));
        }

        return schema;
    }

    public Map<String, List<String>> getSchemaDb() {
        return schemaDb;
    }

}
