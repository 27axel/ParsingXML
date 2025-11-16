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
        xmlProcessor.process();

        System.out.println(xmlService.getTableNames());
        System.out.println(xmlService.getColumnNames("offers"));
        String offersDDL = xmlService.getTableDDL("offers");
        String categoriesDDL = xmlService.getTableDDL("categories");
        String currenciesDDL = xmlService.getTableDDL("currencies");

        database.executeSQL(offersDDL);
        database.executeSQL(categoriesDDL);
        database.executeSQL(currenciesDDL);
        xmlService.update();

    }

}
