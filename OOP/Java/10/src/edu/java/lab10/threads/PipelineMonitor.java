package edu.java.lab10.threads;

import org.apache.log4j.Logger;
import edu.java.lab10.exception.PipelineAbortedException;

/**
 * Monitor that synchronizes the three threads of the pipeline.
 * A thread that must wait sleeps in {@link #awaitStage(Stage)} or
 * {@link #awaitEditsConfirmed()} (wait) until another thread calls
 * {@link #advanceTo(Stage)} or {@link #confirmEditing()} (notifyAll),
 * so nobody polls a flag and wastes the processor time.
 *
 * @author Beznogov A.V.
 * @version 6.0
 */
public final class PipelineMonitor {
	/** DEBUG показывает переходы до пробуждения ожидающих потоков. */
	private static final Logger log = Logger.getLogger(PipelineMonitor.class);
	private Stage stage = Stage.LOADING;
	private boolean editsConfirmed;
	private String failure;

	/**
	 * Moves the pipeline to the next stage and wakes up all waiting threads.
	 * A move back (or to the same stage) is ignored.
	 *
	 * @param next The stage that starts now
	 */
	public synchronized void advanceTo(Stage next) {
		if (next.compareTo(stage) > 0) {
			log.debug(stage + " -> " + next);
			stage = next;
			notifyAll();
		}
	}

	/**
	 * Blocks the calling thread until the pipeline reaches the stage.
	 *
	 * @param needed The stage the caller waits for
	 * @throws InterruptedException     The thread was interrupted while waiting
	 * @throws PipelineAbortedException Another thread failed, the stage will never come
	 */
	public synchronized void awaitStage(Stage needed) throws InterruptedException, PipelineAbortedException {
		while (stage.compareTo(needed) < 0 && failure == null) {
			wait();
		}
		if (stage.compareTo(needed) < 0) {
			throw new PipelineAbortedException(failure);
		}
	}

	/**
	 * The user has finished editing the table. Called from the event
	 * dispatch thread when the "Done" button is pressed.
	 */
	public synchronized void confirmEditing() {
		log.debug("Правки подтверждены");
		editsConfirmed = true;
		notifyAll();
	}

	/**
	 * Blocks the calling thread until the user finishes editing the table.
	 *
	 * @throws InterruptedException     The thread was interrupted while waiting
	 * @throws PipelineAbortedException Another thread failed, the user is no longer waited for
	 */
	public synchronized void awaitEditsConfirmed() throws InterruptedException, PipelineAbortedException {
		while (!editsConfirmed && failure == null) {
			wait();
		}
		if (!editsConfirmed) {
			throw new PipelineAbortedException(failure);
		}
	}

	/**
	 * Stops the pipeline: all threads waiting for a stage or for the user abort.
	 *
	 * @param reason What went wrong
	 * @return true if this is the first failure (and so it should be shown to the user)
	 */
	public synchronized boolean fail(String reason) {
		if (failure != null) {
			return false;
		}
		failure = reason;
		notifyAll();
		return true;
	}
}
