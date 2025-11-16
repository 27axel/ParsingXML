package xml;

public class XmlFixer {

    public String fixXml(String xml) {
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

}
