package xml;

import groovy.xml.slurpersupport.GPathResult;
import java.util.List;
import java.util.Map;

public class XmlProcessor {

    private Map<String, List<String>> schemaDb;
    private final XmlExtractor extractor;
    private final XmlLoader loader;
    private final XmlFixer fixer;
    private final XmlParser parser;
    private final XmlValidator validator;
    private final String url;
    private GPathResult root;

    public XmlProcessor(String url) {
        extractor = new XmlExtractor();
        loader = new XmlLoader();
        fixer = new XmlFixer();
        parser = new XmlParser();
        validator = new XmlValidator();
        this.url = url;
    }

    public void process() {
        try {
            String xml = loader.loadRawXml(url);
            if (!validator.isValid(xml)) {
                xml = fixer.fixXml(xml);
                if (!validator.isValid(xml)) {
                    throw new RuntimeException("XML не удалось восстановить");
                }
            }

            root = parser.parse(xml);
            schemaDb = extractor.extractSchema(root);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка обработки XML", e);
        }
    }

    public Map<String, List<String>> getSchemaDb() {
        return schemaDb;
    }

    public List<String> extractTableNames() {
        ensureProcessed();
        return extractor.extractTableNames(root);
    }

    public List<String> extractFields(String tableName) {
        ensureProcessed();
        return extractor.extractFields(tableName, root);
    }

    public List<Map<String, String>> extractRows(String tableName) {
        ensureProcessed();
        return extractor.extractRows(tableName, root);
    }

    private void ensureProcessed() {
        if (root == null || schemaDb == null) {
            throw new IllegalStateException("XML не обработан. Вызовите process() перед использованием.");
        }
    }

}
