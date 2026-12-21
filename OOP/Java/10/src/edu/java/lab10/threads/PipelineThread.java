package edu.java.lab10.threads;

import org.apache.log4j.Logger;
import edu.java.lab10.AppConfig;
import edu.java.lab10.exception.PipelineAbortedException;
import edu.java.lab10.exception.StageFailedException;

/**
 * Base class of the pipeline threads. A subclass describes only its own stage
 * in {@link #work()}; the common handling of the errors is here.
 *
 * @author Beznogov A.V.
 * @version 6.0
 */
abstract class PipelineThread extends Thread {
	/** Имя конкретного класса позволяет отличить три этапа в журнале. */
	private final Logger log = Logger.getLogger(getClass());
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

	/**
	 * INFO отмечает запуск и успешное окончание этапа. WARN фиксирует
	 * причину сбоя, прерывание или отмену вслед за ошибкой другого потока.
	 * Стек записывается только для исходного исключения.
	 */
	@Override
	public final void run() {
		log.info("Запуск этапа");
		say("запущен");
		try {
			work();
			log.info("Этап завершён");
			say("завершен");
		} catch (PipelineAbortedException e) {
			log.warn("Отмена после ошибки другого потока");
			say("остановлен: другой поток завершился с ошибкой");
		} catch (StageFailedException e) {
			log.warn(e.getTitle(), e);
			fail(e.getTitle(), e.getMessage());
		} catch (InterruptedException e) {
			log.warn("Этап прерван", e);
			Thread.currentThread().interrupt();
			ctx.monitor().fail("поток прерван");
			say("прерван");
		} catch (RuntimeException e) {
			log.warn("Ошибка выполнения", e);
			fail("Ошибка потоков", e.toString());
		}
	}

	/**
	 * Stops the pipeline and, if it is the first failure, shows the error.
	 */
	private void fail(String title, String message) {

		if (ctx.monitor().fail(getName() + ": " + message)) {
			ctx.listener().onError(title, message);
		}
	}

	/**
	 * DEBUG дублирует строку состояния с подробностями ожидания, чтения
	 * и записи файлов. Содержимое строк таблицы в журнал не передаётся.
	 *
	 * @param text What the thread is doing
	 */
	protected void say(String text) {
		String line = getName() + ": " + text;
		log.debug(text);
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
