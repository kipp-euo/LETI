package edu.java.lab10.ui;

import java.awt.Component;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.table.TableModel;
import edu.java.lab10.AppConfig;
import edu.java.lab10.exception.EmptySearchNameException;

/**
 * Panel with the view selector and the search of clients by name.
 * Implements exception handling for empty search queries.
 *
 * @author Beznogov A.V.
 * @version 6.0
 */
final class SearchPanel extends JPanel {
	private final Component parent;
	private final TableModel tableModel;
	private final JTextField searchField;

	/**
	 * @param parent     Component that owns the message dialogs
	 * @param tableModel Model of the table to search in
	 */
	SearchPanel(Component parent, TableModel tableModel) {
		super(new FlowLayout(FlowLayout.LEFT));
		this.parent = parent;
		this.tableModel = tableModel;
		JComboBox<String> viewCombo = new JComboBox<>(new String[] {
				"Подписки клиентов",
				"Номенклатура газет и журналов",
				"Список почтальонов",
				"Отчет о доставке"
		});
		searchField = new JTextField(AppConfig.SEARCH_PLACEHOLDER, 22);
		JButton searchBtn = new JButton("Найти");
		searchBtn.addActionListener(e -> search());
		add(viewCombo);
		add(searchField);
		add(searchBtn);
	}

	/**
	 * Checks if the name for a search is valid.
	 *
	 * @throws EmptySearchNameException No name was specified
	 */
	private void checkSearchName() throws EmptySearchNameException {
		String name = searchField.getText().trim();
		if (name.isEmpty() || name.equals(AppConfig.SEARCH_PLACEHOLDER)) {
			throw new EmptySearchNameException();
		}
	}

	/**
	 * Shows the clients whose name contains the query (the case is ignored).
	 */
	private void search() {
		try {
			checkSearchName();
			String query = searchField.getText().trim().toLowerCase();
			List<String> found = new ArrayList<>();
			for (int i = 0; i < tableModel.getRowCount(); i++) {
				String name = String.valueOf(tableModel.getValueAt(i, AppConfig.CLIENT_COLUMN));
				if (name.toLowerCase().contains(query)) {
					found.add(tableModel.getValueAt(i, AppConfig.ID_COLUMN) + " — " + name);
				}
			}
			JOptionPane.showMessageDialog(parent,
					found.isEmpty() ? "Совпадений не найдено." : "Подходящие клиенты:\n" + String.join("\n", found),
					"Результаты поиска", JOptionPane.INFORMATION_MESSAGE);
		} catch (EmptySearchNameException ex) {
			JOptionPane.showMessageDialog(parent, ex.getMessage(),
					"Ошибка поиска", JOptionPane.WARNING_MESSAGE);
		}
	}
}
