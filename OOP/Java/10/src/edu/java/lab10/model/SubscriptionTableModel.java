package edu.java.lab10.model;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import edu.java.lab10.AppConfig;

/**
 * Model of the subscriptions table. Besides the usual model operations it
 * can hand out and replace the whole content as a list of rows.
 * <p>
 * Like every Swing model, it must be used on the event dispatch thread only.
 *
 * @author Beznogov A.V.
 * @version 6.0
 */
public class SubscriptionTableModel extends DefaultTableModel {
	private static final Object[][] SAMPLE_DATA = {
			{ "0001", "Иванов И. И.", "Невский пр., д. 12, кв. 4", "Газета 'СПб ведомости'", "Смирнов А. В." },
			{ "0002", "Петров П. С.", "ул. Пушкина, д. 5, кв. 18", "Журнал 'Наука и жизнь'", "Васильева Е. Н." },
			{ "0003", "Сидорова А. М.", "Садовая ул., д. 28, кв. 2", "Газета 'АиФ'", "Смирнов А. В." },
			{ "0004", "Кузнецов Д. В.", "пер. Гривцова, д. 3, кв. 11", "Журнал 'Вокруг света'", "Николаев К. М." },
			{ "0005", "Михайлова О. И.", "ул. Марата, д. 45, кв. 9", "Газета 'Коммерсантъ'", "Васильева Е. Н." }
	};

	private boolean editable = true;

	private SubscriptionTableModel(Object[][] data) {
		super(data, AppConfig.COLUMNS.toArray());
	}

	/**
	 * Creates a model with the initial content of the application.
	 *
	 * @return New model filled with sample subscriptions
	 */
	public static SubscriptionTableModel withSampleData() {
		return new SubscriptionTableModel(SAMPLE_DATA);
	}

	/**
	 * Allows or forbids editing of the cells. The pipeline forbids it while the
	 * threads work with the data and allows it only for the editing stage.
	 *
	 * @param editable true if the user may edit the cells
	 */
	public void setEditable(boolean editable) {
		this.editable = editable;
	}

	@Override
	public boolean isCellEditable(int row, int column) {
		return editable;
	}

	/**
	 * Copies the whole content of the model.
	 *
	 * @return Rows of the table; empty cells are empty strings
	 */
	public List<String[]> snapshot() {
		List<String[]> rows = new ArrayList<>();
		for (int i = 0; i < getRowCount(); i++) {
			String[] cells = new String[getColumnCount()];
			for (int j = 0; j < cells.length; j++) {
				Object value = getValueAt(i, j);
				cells[j] = value == null ? "" : value.toString();
			}
			rows.add(cells);
		}
		return rows;
	}

	/**
	 * Replaces the whole content of the model.
	 *
	 * @param rows New rows of the table
	 */
	public void replaceRows(List<String[]> rows) {
		setRowCount(0);
		for (String[] cells : rows) {
			addRow(cells);
		}
	}

	/**
	 * @return ID for a row that is going to be appended to the table
	 */
	public String nextId() {
		return String.format("%04d", getRowCount() + 1);
	}
}
