package edu.java.lab10.ui;

/**
 * What the toolbar buttons do. The toolbar knows nothing about the window,
 * it just runs these actions.
 *
 * @param open          Load the table from an XML file
 * @param save          Save the table to an XML file
 * @param add           Add a row
 * @param delete        Delete the selected row
 * @param pdf           Build the PDF report (lab 7, in the event thread)
 * @param html          Build the HTML report (lab 7, in the event thread)
 * @param threads       Load, edit and build the HTML report in three parallel
 *                      threads
 * @param finishEditing The user has finished editing, the threads may go on
 */
record ToolBarActions(Runnable open, Runnable save, Runnable add, Runnable delete,
		Runnable pdf, Runnable html, Runnable threads, Runnable finishEditing) {
}
