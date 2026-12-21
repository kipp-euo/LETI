package edu.java.lab10;

import java.util.List;

/**
 * Constants shared by all parts of the application.
 *
 * @author Beznogov A.V.
 * @version 6.0
 */
public final class AppConfig {
	/** Text shown in the search field by default. */
	public static final String SEARCH_PLACEHOLDER = "Поиск по ФИО или издан.";
	/** Name of the root element of the XML document. */
	public static final String ROOT_TAG = "subscriptions";
	/** Name of the element describing one table row. */
	public static final String ROW_TAG = "subscription";
	/** Attribute names of the row element, in the order of table columns. */
	public static final List<String> ATTRS = List.of("id", "client", "address", "publication", "postman");
	/** Titles of the table columns. */
	public static final List<String> COLUMNS = List.of("ID", "ФИО Клиента", "Адрес доставки", "Издание", "Почтальон");
	/** Index of the ID column. */
	public static final int ID_COLUMN = 0;
	/** Index of the client name column. */
	public static final int CLIENT_COLUMN = 1;

	/** XPath of the nodes used as report rows. */
	public static final String REPORT_XPATH = "/" + ROOT_TAG + "/" + ROW_TAG;
	/**
	 * Temporary XML file with the current table content, the data source of the
	 * reports.
	 */
	public static final String DATA_FILE = "report_data.xml";
	/** Report template for the PDF format (first design). */
	public static final String TEMPLATE_PDF = "templates/report1.jrxml";
	/** Report template for the HTML format (second design). */
	public static final String TEMPLATE_HTML = "templates/report2.jrxml";
	/** Path to the generated PDF report. */
	public static final String RESULT_PDF = "reports/report.pdf";
	/** Path to the generated HTML report. */
	public static final String RESULT_HTML = "reports/report.html";

	/**
	 * Pause (in milliseconds) that threads 1 and 3 make inside their stages.
	 * It emulates a slow resource, so the order of the stages is visible in the
	 * status line. Set to 0 to disable.
	 */
	public static final long STAGE_DELAY_MS = 500;

	private AppConfig() {
	}
}
