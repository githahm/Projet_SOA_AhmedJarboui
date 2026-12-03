package tn.fss.donsang.xml;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathFactory;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/** Interrogation du document avec XPath (JAXP : XPathFactory + XPathExpression). */
public class RequetesXPath {

    private final Document document;
    private final XPath xpath = XPathFactory.newInstance().newXPath();

    public RequetesXPath(URL xml) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(false);
        try (InputStream in = xml.openStream()) {
            this.document = dbf.newDocumentBuilder().parse(in);
        }
    }

    /** Évalue une expression renvoyant un ensemble de nœuds ; renvoie leur contenu textuel. */
    public List<String> noeuds(String expression) throws Exception {
        XPathExpression expr = xpath.compile(expression);
        NodeList nodes = (NodeList) expr.evaluate(document, XPathConstants.NODESET);
        List<String> res = new ArrayList<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            Node n = nodes.item(i);
            res.add(n.getTextContent().trim().replaceAll("\\s+", " "));
        }
        return res;
    }

    /** Évalue une expression numérique (count, sum, ...). */
    public double nombre(String expression) throws Exception {
        return (Double) xpath.compile(expression).evaluate(document, XPathConstants.NUMBER);
    }

    /** Évalue une expression renvoyant une chaîne. */
    public String texte(String expression) throws Exception {
        return (String) xpath.compile(expression).evaluate(document, XPathConstants.STRING);
    }
}
