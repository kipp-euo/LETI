package edu.java.lab10.report;

import java.io.File;
import java.util.HashMap;
import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRXmlDataSource;
import net.sf.jasperreports.engine.export.HtmlExporter;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleHtmlExporterOutput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;

/**
 * Building of reports with the JasperReports library.
 *
 * @author Beznogov A.V.
 * @version 6.0
 */
public final class ReportBuilder {
	private ReportBuilder() {
	}

	/**
	 * Builds a report from an XML file and exports it to a PDF or an HTML file.
	 * The format is chosen by the extension of the result file name.
	 *
	 * @param datasource Name of the XML file with the data of the report
	 * @param xpath      XPath expression selecting the nodes used as report rows
	 * @param template   Path to the jrxml report template
	 * @param resultpath Path to the report file (.pdf or .html)
	 * @throws JRException The report cannot be compiled, filled or exported
	 */
	public static void print(String datasource, String xpath, String template, String resultpath)
			throws JRException {
		File parentDir = new File(resultpath).getParentFile();
		if (parentDir != null && !parentDir.exists()) {
			parentDir.mkdirs();
		}
		// Data source: XML file
		JRDataSource ds = new JRXmlDataSource(datasource, xpath);
		// Compile the report from the template
		JasperReport jasperReport = JasperCompileManager.compileReport(template);
		// Fill the report with data
		JasperPrint print = JasperFillManager.fillReport(jasperReport, new HashMap<String, Object>(), ds);
		if (resultpath.toLowerCase().endsWith("pdf")) {
			// Export to PDF
			JRPdfExporter exporter = new JRPdfExporter();
			exporter.setExporterInput(new SimpleExporterInput(print));
			exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(resultpath));
			exporter.exportReport();
		} else {
			// Export to HTML
			HtmlExporter exporter = new HtmlExporter();
			exporter.setExporterInput(new SimpleExporterInput(print));
			exporter.setExporterOutput(new SimpleHtmlExporterOutput(resultpath));
			exporter.exportReport();
		}
	}
}
