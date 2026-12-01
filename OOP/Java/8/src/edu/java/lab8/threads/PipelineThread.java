package edu.java.lab8.threads;

import edu.java.lab8.AppConfig;
import edu.java.lab8.exception.PipelineAbortedException;
import edu.java.lab8.exception.StageFailedException;

/**
 * Base class of the pipeline threads. A subclass describes only its own stage
 * in {@link #work()}; the common handling of the errors is here.
 *
 * @author Beznogov A.V.
 * @version 6.0
 */
abstract class PipelineThread extends Thread {
	protected final PipelineContext ctx;

	/**
	 * @param name Name of the thread, shown in the status line
	 * @param ctx  Data shared by the threads
	 */
	protected PipelineThread(String name, PipelineContext ctx) {
		super(name);
		this.ctx = ctx;
	}

	/**
	 * Stage of the pipeline that this thread is responsible for.
	 *
	 * @throws InterruptedException     The thread was interrupted
	 * @throws PipelineAbortedException Another thread failed while this one was
	 *                                  waiting
	 * @throws StageFailedException     This stage cannot be completed
	 */
	protected abstract void work() throws InterruptedException, PipelineAbortedException, StageFailedException;

	@Override
	public final void run() {
		say("запущен");
		try {
			work();
			say("завершен");
		} catch (PipelineAbortedException e) {
			// The error is already shown by the thread that failed
			say("остановлен: другой поток завершился с ошибкой");
		} catch (StageFailedException e) {
			fail(e.getTitle(), e.getMessage());
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			ctx.monitor().fail("поток прерван");
			say("прерван");
		} catch (RuntimeException e) {
			e.printStackTrace();
			fail("Ошибка потоков", e.toString());
		}
	}

	/**
	 * Stops the pipeline and, if it is the first failure, shows the error.
	 */
	private void fail(String title, String message) {
		System.out.println(getName() + ": ошибка - " + message);
		if (ctx.monitor().fail(getName() + ": " + message)) {
			ctx.listener().onError(title, message);
		}
	}

	/**
	 * Writes a line about the progress of this thread to the console and to the
	 * status line.
	 *
	 * @param text What the thread is doing
	 */
	protected void say(String text) {
		String line = getName() + ": " + text;
		System.out.println(line);
		ctx.listener().onStatus(line);
	}

	/**
	 * Emulates the delay of a slow resource, see {@link AppConfig#STAGE_DELAY_MS}.
	 *
	 * @throws InterruptedException The thread was interrupted while sleeping
	 */
	protected void pause() throws InterruptedException {
		if (AppConfig.STAGE_DELAY_MS > 0) {
			Thread.sleep(AppConfig.STAGE_DELAY_MS);
		}
	}
}
