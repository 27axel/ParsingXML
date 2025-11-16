import db.Database;
import db.generator.SqlGenerator;
import xml.XmlProcessor;
import xml.XmlService;

public class Main {

    public static void main(String[] args) {
        XmlProcessor xmlProcessor = new XmlProcessor("https://expro.ru/bitrix/catalog_export/export_Sai.xml");
        Database database = new Database("jdbc:postgresql://localhost:5432/test_db", "postgres", "postgres");
        SqlGenerator sqlGenerator = new SqlGenerator();
        XmlService xmlService = new XmlService(xmlProcessor, database, sqlGenerator);
        ConsoleApp consoleApp = new ConsoleApp(xmlService);

        xmlProcessor.process();
        consoleApp.run();
    }

}
