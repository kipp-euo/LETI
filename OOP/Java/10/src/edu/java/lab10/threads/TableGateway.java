package edu.java.lab10.threads;

import java.util.List;

/**
 * Access of the worker threads to the table on the screen. Swing components
 * may be touched by the event dispatch thread only, so an implementation moves
 * every call there and returns when the call is done.
 * The methods must not be called from the event dispatch thread itself.
 */
public interface TableGateway {
	/**
	 * Shows the rows in the table instead of its current content.
	 *
	 * @param rows New content of the table
	 * @throws InterruptedException The thread was interrupted while waiting
	 */
	void showRows(List<String[]> rows) throws InterruptedException;

	/**
	 * Copies the content of the table as it is on the screen now, including
	 * the text of the cell that is being edited.
	 *
	 * @return Rows of the table
	 * @throws InterruptedException The thread was interrupted while waiting
	 */
	List<String[]> readRows() throws InterruptedException;
}
