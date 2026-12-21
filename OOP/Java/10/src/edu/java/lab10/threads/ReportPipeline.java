package edu.java.lab10.threads;

import java.io.File;

/**
 * Report pipeline of three parallel threads:
 * <ol>
 * <li>loads the data from an XML file into the table;</li>
 * <li>waits for thread 1, lets the user edit the data and, when the user is
 * done, writes the XML file for the report;</li>
 * <li>builds the HTML report (waits for thread 2).</li>
 * </ol>
 * All three threads are started at once; the order of the work is kept by the
 * {@link PipelineMonitor}, not by the order of the start.
 *
 * @author Beznogov A.V.
 * @version 6.0
 */
public final class ReportPipeline {
	private final PipelineContext ctx;

	/**
	 * @param source   XML file that the first thread loads
	 * @param table    Access to the table on the screen
	 * @param listener Receiver of the progress and error messages
	 */
	public ReportPipeline(File source, TableGateway table, PipelineListener listener) {
		ctx = new PipelineContext(source, new PipelineMonitor(), table, listener);
	}

	/**
	 * Starts the three threads and returns at once. When all of them are
	 * finished, {@link PipelineListener#onFinished()} is called.
	 */
	public void start() {
		Thread[] threads = { new LoadThread(ctx), new EditThread(ctx), new ReportThread(ctx) };
		for (Thread thread : threads) {
			thread.start();
		}
		// The caller is the event dispatch thread, it cannot wait, so a separate thread does the join
		new Thread(() -> {
			joinThreads(threads);
			ctx.listener().onFinished();
		}, "Координатор").start();
	}

	/**
	 * Tells the pipeline that the user has finished editing the table, so
	 * thread 2 may write the XML file. Has an effect after
	 * {@link PipelineListener#onEditingStarted()}.
	 */
	public void finishEditing() {
		ctx.monitor().confirmEditing();
	}

	/**
	 * Waits for the end of the threads.
	 */
	private static void joinThreads(Thread[] threads) {
		for (Thread thread : threads) {
			try {
				thread.join();
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return;
			}
		}
	}
}
