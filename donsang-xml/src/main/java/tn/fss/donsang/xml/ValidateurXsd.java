package tn.fss.donsang.xml;

import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/** Validation d'un document XML par rapport au schéma XSD (JAXP : SchemaFactory + Validator). */
public class ValidateurXsd {

    private final Schema schema;

    public ValidateurXsd(URL xsd) throws Exception {
        SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        this.schema = factory.newSchema(xsd);
    }

    /**
     * Valide le document et renvoie TOUTES les erreurs trouvées (liste vide = document valide).
     * Un ErrorHandler personnalisé évite de s'arrêter à la première erreur.
     */
    public List<String> valider(URL xml) throws Exception {
        List<String> erreurs = new ArrayList<>();
        Validator validator = schema.newValidator();
        validator.setErrorHandler(new ErrorHandler() {
            @Override
            public void warning(SAXParseException e) {
                erreurs.add("[avertissement] " + format(e));
            }

            @Override
            public void error(SAXParseException e) {
                erreurs.add("[erreur] " + format(e));
            }

            @Override
            public void fatalError(SAXParseException e) {
                erreurs.add("[fatale] " + format(e));
            }
        });
        validator.validate(new StreamSource(xml.openStream(), xml.toString()));
        return erreurs;
    }

    private static String format(SAXParseException e) {
        return "ligne " + e.getLineNumber() + ", colonne " + e.getColumnNumber() + " : " + e.getMessage();
    }
}
