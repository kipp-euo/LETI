package edu.java.lab10.threads;

/**
 * Stages of the report pipeline, in the order they follow each other.
 * The current stage says which thread is allowed to work now.
 */
public enum Stage {
	/** Thread 1 loads the XML file into the table. */
	LOADING,
	/**
	 * The data are on the screen: the user edits them, and thread 2 waits for
	 * the end of the editing and then writes the XML file for the report.
	 */
	EDITING,
	/** The XML file is ready: thread 3 builds the HTML report. */
	BUILDING,
	/** The report is built. */
	DONE
}
