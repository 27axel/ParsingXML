package xml;

public class XmlValidator {

    public boolean isValid(String xml) {
        if (xml == null || xml.isEmpty()) return false;

        if (!xml.contains("<yml_catalog") || !xml.contains("</yml_catalog")) return false;

        return true;
    }

}
