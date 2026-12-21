package edu.java.lab10.threads;

import java.io.File;
import edu.java.lab10.AppConfig;
import edu.java.lab10.exception.PipelineAbortedException;
import edu.java.lab10.exception.StageFailedException;
import edu.java.lab10.report.ReportBuilder;
import net.sf.jasperreports.engine.JRException;

/**
 * Thread 3: builds the report in the HTML format. It waits while thread 2
 * edits the data and writes the XML file, and starts only after that.
 *
 * @author Beznogov A.V.
 * @version 6.0
 */
final class ReportThread extends PipelineThread {
	ReportThread(PipelineContext ctx) {
		super("Поток 3 (отчет)", ctx);
	}

	@Override
	protected void work() throws InterruptedException, PipelineAbortedException, StageFailedException {
		say("жду XML-файл для отчета");
		ctx.monitor().awaitStage(Stage.BUILDING); // Sleep until thread 2 has finished
		say("строю HTML-отчет");
		pause();
		try {
			ReportBuilder.print(AppConfig.DATA_FILE, AppConfig.REPORT_XPATH,
					AppConfig.TEMPLATE_HTML, AppConfig.RESULT_HTML);
		} catch (JRException e) {
			throw new StageFailedException("Ошибка отчета", "Не удалось построить отчет:\n" + e.getMessage());
		}
		say("отчет готов: " + AppConfig.RESULT_HTML);
		ctx.monitor().advanceTo(Stage.DONE);
		ctx.listener().onReportReady(new File(AppConfig.RESULT_HTML));
	}
}
