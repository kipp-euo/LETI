package edu.java.lab2.test;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Assume;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import edu.java.lab2.PostWorker;

/**
 * JUnit tests for the Post Office Worker application.
 * The tested class is not modified: its private fields are read via reflection.
 * Tests need a graphical environment and are skipped without it.
 * @author Beznogov A.V.
 * @version 1.0
 */
public class PostWorkerTest {

	private static final String SEARCH_HEADER = "ID клиентов с подходящим ФИО:\n";

	private PostWorker worker;

	@BeforeClass // Фиксируем начало тестирования
	public static void allTestsStarted() {
		Assume.assumeFalse("Нет графического окружения", GraphicsEnvironment.isHeadless());
		System.out.println("Начало тестирования");
	}

	@AfterClass // Фиксируем конец тестирования
	public static void allTestsFinished() {
		System.out.println("Конец тестирования");
	}

	@Before // Создаем и показываем окно перед каждым тестом
	public void testStarted() throws Throwable {
		worker = new PostWorker();
		onEdt(worker::show);
	}

	@After // Закрываем окно после каждого теста
	public void testFinished() throws Throwable {
		JFrame frame = get("mainFrame");
		onEdt(frame::dispose);
	}

	/** Runs the action in the Event Dispatch Thread and rethrows its exception. */
	private void onEdt(Runnable action) throws Throwable {
		try {
			SwingUtilities.invokeAndWait(action);
		} catch (InvocationTargetException e) {
			throw e.getCause();
		}
	}

	/** Reads a private field of the tested object. */
	@SuppressWarnings("unchecked")
	private <T> T get(String name) throws Exception {
		Field field = PostWorker.class.getDeclaredField(name);
		field.setAccessible(true);
		return (T)field.get(worker);
	}

	private JOptionPane findOptionPane(Container container) {
		if (container instanceof JOptionPane) {
			return (JOptionPane)container;
		}
		for (Component child : container.getComponents()) {
			if (child instanceof Container) {
				JOptionPane pane = findOptionPane((Container)child);
				if (pane != null) {
					return pane;
				}
			}
		}
		return null;
	}

	/**
	 * Types the query, presses the search button and returns the text of the
	 * modal dialog, which is closed afterwards.
	 */
	private String search(String query) throws Throwable {
		JTextField searchField = get("searchField");
		JButton searchBtn = get("searchBtn");
		onEdt(() -> searchField.setText(query));
		SwingUtilities.invokeLater(searchBtn::doClick);
		long deadline = System.currentTimeMillis() + 5000;
		while (System.currentTimeMillis() < deadline) {
			for (Window window : Window.getWindows()) {
				if (window instanceof JDialog && window.isVisible()) {
					JOptionPane pane = findOptionPane((JDialog)window);
					if (pane != null) {
						String message = (String)pane.getMessage();
						onEdt(window::dispose);
						return message;
					}
				}
			}
			Thread.sleep(20);
		}
		Assert.fail("Диалог с результатами поиска не появился");
		return null;
	}

	// show()

	@Test
	public void testShow() throws Exception {
		JFrame frame = get("mainFrame");
		Assert.assertEquals("Работник почты", frame.getTitle());
	}

	@Test
	public void testShowVisible() throws Exception {
		JFrame frame = get("mainFrame");
		Assert.assertTrue(frame.isVisible());
	}

	@Test
	public void testShowCloseOperation() throws Exception {
		JFrame frame = get("mainFrame");
		Assert.assertEquals(JFrame.EXIT_ON_CLOSE, frame.getDefaultCloseOperation());
	}

	// create_toolbar()

	@Test
	public void testCreate_toolbar() throws Exception {
		JToolBar toolBar = get("toolBar");
		Assert.assertEquals(5, toolBar.getComponentCount());
	}

	@Test
	public void testCreate_toolbarPosition() throws Exception {
		JFrame frame = get("mainFrame");
		JToolBar toolBar = get("toolBar");
		BorderLayout layout = (BorderLayout)frame.getContentPane().getLayout();
		Assert.assertEquals(BorderLayout.NORTH, layout.getConstraints(toolBar));
	}

	@Test
	public void testCreate_toolbarTooltips() throws Exception {
		JButton addBtn = get("addBtn");
		JButton deleteBtn = get("deleteBtn");
		Assert.assertEquals("Добавить подписку/клиента", addBtn.getToolTipText());
		Assert.assertEquals("Удалить выбранную запись", deleteBtn.getToolTipText());
	}

	// create_table()

	@Test
	public void testCreate_table() throws Exception {
		DefaultTableModel tableModel = get("tableModel");
		Assert.assertEquals(5, tableModel.getRowCount());
		Assert.assertEquals(5, tableModel.getColumnCount());
	}

	@Test
	public void testCreate_tableColumns() throws Exception {
		DefaultTableModel tableModel = get("tableModel");
		Assert.assertEquals("ID", tableModel.getColumnName(0));
		Assert.assertEquals("ФИО Клиента", tableModel.getColumnName(1));
		Assert.assertEquals("Почтальон", tableModel.getColumnName(4));
	}

	@Test
	public void testCreate_tableFirstRow() throws Exception {
		DefaultTableModel tableModel = get("tableModel");
		Assert.assertEquals("0001", tableModel.getValueAt(0, 0));
		Assert.assertEquals("Иванов И. И.", tableModel.getValueAt(0, 1));
	}

	@Test
	public void testCreate_tableUsesModel() throws Exception {
		JTable dataTable = get("dataTable");
		DefaultTableModel tableModel = get("tableModel");
		Assert.assertSame(tableModel, dataTable.getModel());
	}

	// create_bottom_panel()

	@Test
	public void testCreate_bottom_panel() throws Exception {
		JComboBox<String> viewCombo = get("viewCombo");
		Assert.assertEquals(4, viewCombo.getItemCount());
		Assert.assertEquals("Подписки клиентов", viewCombo.getItemAt(0));
	}

	@Test
	public void testCreate_bottom_panelSearchFieldText() throws Exception {
		JTextField searchField = get("searchField");
		Assert.assertEquals("Поиск по ФИО или изданию...", searchField.getText());
	}

	// create_toolbar(): addBtn listener

	@Test
	public void testCreate_toolbarAdd() throws Throwable {
		JButton addBtn = get("addBtn");
		DefaultTableModel tableModel = get("tableModel");
		onEdt(addBtn::doClick);
		Assert.assertEquals(6, tableModel.getRowCount());
	}

	@Test
	public void testCreate_toolbarAddId() throws Throwable {
		JButton addBtn = get("addBtn");
		DefaultTableModel tableModel = get("tableModel");
		onEdt(addBtn::doClick);
		Assert.assertEquals("0006", tableModel.getValueAt(5, 0));
	}

	@Test
	public void testCreate_toolbarAddTwice() throws Throwable {
		JButton addBtn = get("addBtn");
		DefaultTableModel tableModel = get("tableModel");
		onEdt(addBtn::doClick);
		onEdt(addBtn::doClick);
		Assert.assertEquals("0007", tableModel.getValueAt(6, 0));
	}

	// create_toolbar(): deleteBtn listener

	@Test
	public void testCreate_toolbarDelete() throws Throwable {
		JButton deleteBtn = get("deleteBtn");
		JTable dataTable = get("dataTable");
		DefaultTableModel tableModel = get("tableModel");
		onEdt(() -> dataTable.setRowSelectionInterval(1, 1));
		onEdt(deleteBtn::doClick);
		Assert.assertEquals(4, tableModel.getRowCount());
	}

	@Test
	public void testCreate_toolbarDeleteRemovesSelected() throws Throwable {
		JButton deleteBtn = get("deleteBtn");
		JTable dataTable = get("dataTable");
		DefaultTableModel tableModel = get("tableModel");
		onEdt(() -> dataTable.setRowSelectionInterval(1, 1));
		onEdt(deleteBtn::doClick);
		Assert.assertEquals("0003", tableModel.getValueAt(1, 0));
	}

	/** Nothing is selected: getSelectedRow() returns -1 and removeRow(-1) fails. */
	@Test(expected = ArrayIndexOutOfBoundsException.class)
	public void testCreate_toolbarDeleteNoSelection() throws Throwable {
		JButton deleteBtn = get("deleteBtn");
		onEdt(deleteBtn::doClick);
	}

	// create_bottom_panel(): searchBtn listener

	@Test
	public void testCreate_bottom_panelSearchFound() throws Throwable {
		Assert.assertEquals(SEARCH_HEADER + "0001", search("Иванов"));
	}

	@Test
	public void testCreate_bottom_panelSearchSeveralFound() throws Throwable {
		Assert.assertEquals(SEARCH_HEADER + "0001, 0002, 0003, 0004, 0005", search("."));
	}

	@Test
	public void testCreate_bottom_panelSearchNotFound() throws Throwable {
		Assert.assertEquals(SEARCH_HEADER, search("Несуществующий"));
	}

	@Test
	public void testCreate_bottom_panelSearchEmptyQuery() throws Throwable {
		Assert.assertEquals(SEARCH_HEADER + "0001, 0002, 0003, 0004, 0005", search(""));
	}

	@Test
	public void testCreate_bottom_panelSearchIsCaseSensitive() throws Throwable {
		Assert.assertEquals(SEARCH_HEADER, search("иванов"));
	}

	@Test
	public void testCreate_bottom_panelSearchDefaultText() throws Throwable {
		Assert.assertEquals(SEARCH_HEADER, search("Поиск по ФИО или изданию..."));
	}

	/** A row added by addBtn has an empty name (null), so name.contains() fails. */
	@Test(expected = NullPointerException.class)
	public void testCreate_bottom_panelSearchAfterAdd() throws Throwable {
		JButton addBtn = get("addBtn");
		JButton searchBtn = get("searchBtn");
		onEdt(addBtn::doClick);
		onEdt(searchBtn::doClick);
	}
}
