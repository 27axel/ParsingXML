package xml;

import groovy.xml.XmlSlurper;
import groovy.xml.slurpersupport.GPathResult;

public class XmlParser {

    public GPathResult parse(String xml) {
        try {
            XmlSlurper slurper = new XmlSlurper(false, false);
            slurper.setFeature("http://apache.org/xml/features/disallow-doctype-decl", false);
            slurper.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);

            return slurper.parseText(xml);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка обработки", e);
        }
    }

}
