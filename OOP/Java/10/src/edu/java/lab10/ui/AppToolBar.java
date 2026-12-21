package edu.java.lab10.ui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JToolBar;

/**
 * Toolbar of the application: Open file, Save file, Add row (+), Edit,
 * Delete row (trash bin), the report buttons (PDF, HTML), the button that
 * starts the three parallel threads and the "Done" button that ends the
 * editing stage of the threads.
 *
 * @author Beznogov A.V.
 * @version 6.0
 */
final class AppToolBar extends JToolBar {
	/** What the user may do now. */
	enum Mode {
		/** No threads are running: everything is available except "Done". */
		IDLE,
		/** The threads are working with the data: everything is locked. */
		RUNNING,
		/**
		 * The user edits the table for the threads: only Add, Delete and "Done" are
		 * available.
		 */
		EDITING
	}

	private final List<JButton> buttons = new ArrayList<>();
	private final List<JButton> rowButtons = new ArrayList<>();
	private JButton finishButton;

	AppToolBar(ToolBarActions actions) {
		super("Панель управления");
		addButton(new JButton(new ImageIcon("./img/open.png")), "Открыть XML-файл", actions.open());
		addButton(new JButton(new ImageIcon("./img/save.png")), "Сохранить в XML-файл", actions.save());
		rowButtons.add(addButton(new JButton(new ImageIcon("./img/add.png")),
				"Добавить подписку/клиента", actions.add()));
		// The cells are edited right in the table, so this button has no action of its
		// own
		addButton(new JButton(new ImageIcon("./img/edit.png")), "Редактировать выбранную запись", null);
		rowButtons.add(addButton(new JButton(new ImageIcon("./img/delete.png")),
				"Удалить выбранную запись", actions.delete()));
		addSeparator();
		addButton(new JButton("PDF"), "Сформировать отчет в формате PDF", actions.pdf());
		addButton(new JButton("HTML"), "Сформировать отчет в формате HTML", actions.html());
		addSeparator();
		addButton(new JButton("Потоки"),
				"Загрузить XML, отредактировать данные и построить HTML-отчет в трех параллельных потоках",
				actions.threads());
		finishButton = new JButton("Готово");
		finishButton.setToolTipText("Завершить редактирование: потоки запишут XML и построят отчет");
		finishButton.addActionListener(e -> actions.finishEditing().run());
		add(finishButton);
		setMode(Mode.IDLE);
	}

	private JButton addButton(JButton button, String toolTip, Runnable action) {
		button.setToolTipText(toolTip);
		if (action != null) {
			button.addActionListener(e -> action.run());
		}
		buttons.add(button);
		add(button);
		return button;
	}

	/**
	 * Enables the buttons that fit the mode and disables the others.
	 *
	 * @param mode What the user may do now
	 */
	void setMode(Mode mode) {
		for (JButton button : buttons) {
			button.setEnabled(mode == Mode.IDLE);
		}
		for (JButton button : rowButtons) {
			button.setEnabled(mode != Mode.RUNNING);
		}
		finishButton.setEnabled(mode == Mode.EDITING);
	}
}
