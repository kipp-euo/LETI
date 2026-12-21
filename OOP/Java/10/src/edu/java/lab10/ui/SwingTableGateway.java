package edu.java.lab10.ui;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import edu.java.lab10.model.SubscriptionTableModel;
import edu.java.lab10.threads.TableGateway;

/**
 * Gives the worker threads access to the table: every call is executed on the
 * event dispatch thread, and the calling thread waits until it is done.
 *
 * @author Beznogov A.V.
 * @version 6.0
 */
final class SwingTableGateway implements TableGateway {
	private final JTable table;
	private final SubscriptionTableModel model;

	SwingTableGateway(JTable table, SubscriptionTableModel model) {
		this.table = table;
		this.model = model;
	}

	/**
	 * Commits the cell that is being edited, so its text is not lost.
	 * Must be called on the event dispatch thread.
	 *
	 * @return false if the cell editor refused to stop
	 */
	boolean commitEdit() {
		return !table.isEditing() || table.getCellEditor().stopCellEditing();
	}

	/**
	 * Copies the content of the table. Must be called on the event dispatch thread.
	 *
	 * @return Rows of the table
	 */
	List<String[]> currentRows() {
		commitEdit();
		return model.snapshot();
	}

	/**
	 * Replaces the content of the table. Must be called on the event dispatch thread.
	 * The cell being edited is committed first, so the replacement cannot clash with it.
	 *
	 * @param rows New rows of the table
	 */
	void setRows(List<String[]> rows) {
		commitEdit();
		model.replaceRows(rows);
	}

	@Override
	public void showRows(List<String[]> rows) throws InterruptedException {
		onEventThread(() -> setRows(rows));
	}

	@Override
	public List<String[]> readRows() throws InterruptedException {
		List<String[]> result = new ArrayList<>();
		onEventThread(() -> result.addAll(currentRows()));
		return result;
	}

	/**
	 * Runs the task on the event dispatch thread and waits for its end.
	 */
	private static void onEventThread(Runnable task) throws InterruptedException {
		try {
			SwingUtilities.invokeAndWait(task);
		} catch (InvocationTargetException e) {
			Throwable cause = e.getCause();
			if (cause instanceof RuntimeException runtime) {
				throw runtime;
			}
			throw new IllegalStateException(cause);
		}
	}
}
