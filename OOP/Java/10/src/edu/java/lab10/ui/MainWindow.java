package edu.java.lab10.ui;

import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.FileDialog;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import org.xml.sax.SAXException;
import edu.java.lab10.AppConfig;
import edu.java.lab10.exception.InvalidXmlStructureException;
import edu.java.lab10.exception.NoRowSelectedException;
import edu.java.lab10.model.SubscriptionTableModel;
import edu.java.lab10.report.ReportBuilder;
import edu.java.lab10.threads.PipelineListener;
import edu.java.lab10.threads.ReportPipeline;
import edu.java.lab10.xml.XmlStorage;
import net.sf.jasperreports.engine.JRException;

/**
 * Main window of the Post Office Worker application with exception handling,
 * saving/loading of table data to/from an XML file (DOM), building reports in
 * PDF and HTML formats (JasperReports) and a pipeline of three parallel threads
 * that loads the data, waits while the user edits them, writes the XML file
 * and builds the HTML report.
 *
 * @author Beznogov A.V.
 * @version 6.0
 */
public class MainWindow {
	private final JFrame frame = new JFrame("Работник почты");
	private final SubscriptionTableModel tableModel = SubscriptionTableModel.withSampleData();
	private final JTable dataTable = new JTable(tableModel);
	private final SwingTableGateway gateway = new SwingTableGateway(dataTable, tableModel);
	private final JLabel statusLabel = new JLabel(" ");
	private AppToolBar toolBar;
	private ReportPipeline pipeline;

	/**
	 * Builds and shows the main window of the application.
	 * Must be called on the event dispatch thread.
	 */
	public void show() {
		frame.setSize(850, 500);
		frame.setLocationRelativeTo(null);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setLayout(new BorderLayout());

		toolBar = new AppToolBar(new ToolBarActions(
				this::loadFromFile, this::saveToFile, this::addRow, this::deleteRow,
				() -> buildReport(true), () -> buildReport(false),
				this::startThreads, this::finishEditing));
		frame.add(toolBar, BorderLayout.NORTH);
		frame.add(new JScrollPane(dataTable), BorderLayout.CENTER);

		statusLabel.setBorder(BorderFactory.createEmptyBorder(2, 8, 4, 8));
		JPanel bottomPanel = new JPanel(new BorderLayout());
		bottomPanel.add(new SearchPanel(frame, tableModel), BorderLayout.NORTH);
		bottomPanel.add(statusLabel, BorderLayout.SOUTH);
		frame.add(bottomPanel, BorderLayout.SOUTH);

		frame.setVisible(true);
	}

	/**
	 * Shows a message about an error.
	 */
	private void showError(String title, String message) {
		JOptionPane.showMessageDialog(frame, message, title, JOptionPane.ERROR_MESSAGE);
	}

	/**
	 * Adds an empty row with the next ID.
	 */
	private void addRow() {
		tableModel.addRow(new Object[] { tableModel.nextId(), "", "", "", "" });
	}

	/**
	 * Checks if a row was selected before deletion.
	 *
	 * @throws NoRowSelectedException No row was selected
	 */
	private void checkSelectedRow() throws NoRowSelectedException {
		if (dataTable.getSelectedRow() == -1) {
			throw new NoRowSelectedException();
		}
	}

	/**
	 * Deletes the selected row. Shows a warning if no row is selected.
	 */
	private void deleteRow() {
		try {
			checkSelectedRow();
			tableModel.removeRow(dataTable.getSelectedRow());
		} catch (NoRowSelectedException ex) {
			JOptionPane.showMessageDialog(frame, ex.getMessage(),
					"Ошибка удаления", JOptionPane.WARNING_MESSAGE);
		}
	}

	/**
	 * Saves the content of the data table to an XML file chosen by the user.
	 * Shows an error message if the document cannot be built or written.
	 */
	private void saveToFile() {
		String fileName = FileDialogs.choose(frame, "Сохранение данных", FileDialog.SAVE);
		if (fileName == null) {
			return;
		}
		try {
			XmlStorage.write(gateway.currentRows(), new File(fileName));
		} catch (ParserConfigurationException | TransformerException e) {
			e.printStackTrace();
			showError("Ошибка сохранения", "Не удалось сформировать XML:\n" + e.getMessage());
		}
	}

	/**
	 * Loads the content of the data table from an XML file.
	 * The document is parsed and checked first, and only then the table is
	 * cleared, so a broken file does not destroy the current data.
	 * Shows an error message if the file is missing, not well-formed
	 * or has a wrong structure.
	 */
	private void loadFromFile() {
		String fileName = FileDialogs.choose(frame, "Загрузка данных", FileDialog.LOAD);
		if (fileName == null) {
			return;
		}
		try {
			List<String[]> rows = XmlStorage.read(new File(fileName));
			gateway.setRows(rows);
		} catch (SAXException e) {
			e.printStackTrace();
			showError("Ошибка загрузки", "Файл не является корректным XML:\n" + e.getMessage());
		} catch (IOException e) {
			e.printStackTrace();
			showError("Ошибка загрузки", "Не удалось прочитать файл:\n" + e.getMessage());
		} catch (ParserConfigurationException | InvalidXmlStructureException e) {
			e.printStackTrace();
			showError("Ошибка загрузки", e.getMessage());
		}
	}

	/**
	 * Builds a report from the current table content in the event dispatch thread
	 * (the way it was done in lab 7): the table is written to a temporary XML
	 * file, which is used as the data source of the report.
	 * Shows an error message if the report cannot be built.
	 *
	 * @param pdf true for the PDF report (first template),
	 *            false for the HTML report (second template)
	 */
	private void buildReport(boolean pdf) {
		String template = pdf ? AppConfig.TEMPLATE_PDF : AppConfig.TEMPLATE_HTML;
		String result = pdf ? AppConfig.RESULT_PDF : AppConfig.RESULT_HTML;
		try {
			XmlStorage.write(gateway.currentRows(), new File(AppConfig.DATA_FILE));
			ReportBuilder.print(AppConfig.DATA_FILE, AppConfig.REPORT_XPATH, template, result);
		} catch (JRException | ParserConfigurationException | TransformerException e) {
			e.printStackTrace();
			showError("Ошибка отчета", "Не удалось построить отчет:\n" + e.getMessage());
			return;
		}
		openReport(new File(result));
	}

	/**
	 * Tells the user where the report is and opens it in the default application.
	 *
	 * @param report The finished report file
	 */
	private void openReport(File report) {
		JOptionPane.showMessageDialog(frame,
				"Отчет сформирован: " + report.getAbsolutePath(),
				"Отчет", JOptionPane.INFORMATION_MESSAGE);
		if (Desktop.isDesktopSupported()) {
			try {
				Desktop.getDesktop().open(report);
			} catch (IOException | UnsupportedOperationException e) {
				// The report is built, but there is no program to show it
				e.printStackTrace();
				statusLabel.setText("Отчет готов, но открыть его не удалось: " + e.getMessage());
			}
		}
	}

	/**
	 * Asks for an XML file and starts the pipeline of three threads:
	 * load the file, let the user edit the data and write the XML for the
	 * report, build the HTML report. The buttons are locked until the threads
	 * finish, except the editing stage, when the user may edit the table.
	 */
	private void startThreads() {
		String fileName = FileDialogs.choose(frame, "Загрузка данных (поток 1)", FileDialog.LOAD);
		if (fileName != null) {
			runPipeline(new File(fileName));
		}
	}

	private void runPipeline(File source) {
		tableModel.setEditable(false);
		toolBar.setMode(AppToolBar.Mode.RUNNING);
		statusLabel.setText("Запуск потоков...");
		pipeline = new ReportPipeline(source, gateway, new UiPipelineListener());
		pipeline.start();
	}

	/**
	 * The user has finished editing: the table is locked again and the
	 * second thread is allowed to write the XML file.
	 */
	private void finishEditing() {
		if (!gateway.commitEdit()) {
			return; // The cell editor does not accept the value yet
		}
		tableModel.setEditable(false);
		toolBar.setMode(AppToolBar.Mode.RUNNING);
		statusLabel.setText("Редактирование завершено, потоки продолжают работу...");
		pipeline.finishEditing();
	}

	/**
	 * Shows the events of the pipeline in the window. The events come from the
	 * worker threads, so every one is passed to the event dispatch thread.
	 */
	private final class UiPipelineListener implements PipelineListener {
		@Override
		public void onStatus(String message) {
			SwingUtilities.invokeLater(() -> statusLabel.setText(message));
		}

		@Override
		public void onEditingStarted() {
			SwingUtilities.invokeLater(() -> {
				tableModel.setEditable(true);
				toolBar.setMode(AppToolBar.Mode.EDITING);
				statusLabel.setText("Отредактируйте таблицу (можно добавлять и удалять строки) и нажмите «Готово»");
			});
		}

		@Override
		public void onError(String title, String message) {
			SwingUtilities.invokeLater(() -> showError(title, message));
		}

		@Override
		public void onReportReady(File report) {
			SwingUtilities.invokeLater(() -> openReport(report));
		}

		@Override
		public void onFinished() {
			SwingUtilities.invokeLater(() -> {
				pipeline = null;
				tableModel.setEditable(true);
				toolBar.setMode(AppToolBar.Mode.IDLE);
				statusLabel.setText("Потоки завершены");
			});
		}
	}
}
