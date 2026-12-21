package edu.java.lab10.xml;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import edu.java.lab10.AppConfig;
import edu.java.lab10.exception.InvalidXmlStructureException;

/**
 * Reading and writing of the table content as an XML file (DOM).
 * The root element is <subscriptions>, every table row is a
 * <subscription> element whose attributes hold the cell values.
 * <p>
 * The class works with plain lists of rows and has no Swing code, so it
 * can be called from any thread.
 *
 * @author Beznogov A.V.
 * @version 6.0
 */
public final class XmlStorage {
	private XmlStorage() {
	}

	/**
	 * Creates a DOM parser. External entities and DTDs are forbidden,
	 * so a foreign XML file cannot make the parser read other files.
	 *
	 * @return New document builder
	 * @throws ParserConfigurationException The parser cannot be created
	 */
	private static DocumentBuilder createBuilder() throws ParserConfigurationException {
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
		factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
		factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
		factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
		factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
		return factory.newDocumentBuilder();
	}

	/**
	 * Writes rows of the table to an XML file.
	 *
	 * @param rows Rows to write, every row holds one value per attribute
	 * @param file File to write
	 * @throws ParserConfigurationException The parser cannot be created
	 * @throws TransformerException         The document cannot be written
	 */
	public static void write(List<String[]> rows, File file)
			throws ParserConfigurationException, TransformerException {
		Document doc = createBuilder().newDocument(); // Empty document
		Element root = doc.createElement(AppConfig.ROOT_TAG); // Root element
		doc.appendChild(root);
		for (String[] cells : rows) { // For all rows
			Element row = doc.createElement(AppConfig.ROW_TAG);
			root.appendChild(row);
			for (int j = 0; j < AppConfig.ATTRS.size(); j++) { // For all columns
				row.setAttribute(AppConfig.ATTRS.get(j), cells[j] == null ? "" : cells[j]);
			}
		}
		TransformerFactory factory = TransformerFactory.newInstance();
		factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
		Transformer trans = factory.newTransformer();
		trans.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
		trans.setOutputProperty(OutputKeys.INDENT, "yes");
		trans.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
		// StreamResult(File) writes bytes itself, so the UTF-8 encoding is respected
		trans.transform(new DOMSource(doc), new StreamResult(file));
	}

	/**
	 * Reads rows of the table from an XML file. The whole document is parsed and
	 * checked before anything is returned, so a broken file gives no partial data.
	 *
	 * @param file File to read
	 * @return Rows of the table; a missing attribute gives an empty cell
	 * @throws ParserConfigurationException The parser cannot be created
	 * @throws SAXException                 The file is not well-formed XML
	 * @throws IOException                  The file cannot be read
	 * @throws InvalidXmlStructureException The root element is wrong
	 */
	public static List<String[]> read(File file)
			throws ParserConfigurationException, SAXException, IOException, InvalidXmlStructureException {
		Document doc = createBuilder().parse(file); // Read the document
		doc.getDocumentElement().normalize(); // Normalize the tree
		Element root = doc.getDocumentElement();
		if (!AppConfig.ROOT_TAG.equals(root.getTagName())) {
			throw new InvalidXmlStructureException(root.getTagName(), AppConfig.ROOT_TAG);
		}
		List<String[]> rows = new ArrayList<>();
		NodeList nodes = root.getElementsByTagName(AppConfig.ROW_TAG);
		for (int i = 0; i < nodes.getLength(); i++) {
			Node node = nodes.item(i);
			if (node.getNodeType() != Node.ELEMENT_NODE) {
				continue;
			}
			Element row = (Element) node;
			String[] cells = new String[AppConfig.ATTRS.size()];
			for (int j = 0; j < cells.length; j++) {
				cells[j] = row.getAttribute(AppConfig.ATTRS.get(j)); // "" if the attribute is missing
			}
			rows.add(cells);
		}
		return rows;
	}
}
