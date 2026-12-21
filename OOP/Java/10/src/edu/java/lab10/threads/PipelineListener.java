package edu.java.lab10.threads;

import java.io.File;

/**
 * Receiver of the events of the pipeline. All methods are called from the
 * worker threads, so an implementation that touches Swing must switch to the
 * event dispatch thread itself.
 */
public interface PipelineListener {
	/**
	 * A thread reports what it is doing now.
	 *
	 * @param message Text for the status line
	 */
	void onStatus(String message);

	/**
	 * The data are loaded and the user may edit them. The pipeline waits until
	 * {@link ReportPipeline#finishEditing()} is called.
	 */
	void onEditingStarted();

	/**
	 * The pipeline failed. Called once, for the first failure only.
	 *
	 * @param title   Title of the error dialog
	 * @param message Text of the error
	 */
	void onError(String title, String message);

	/**
	 * The report is built.
	 *
	 * @param report The HTML file with the report
	 */
	void onReportReady(File report);

	/**
	 * All three threads have finished, successfully or not.
	 */
	void onFinished();
}
