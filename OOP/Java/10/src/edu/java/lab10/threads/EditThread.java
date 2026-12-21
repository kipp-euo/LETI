package edu.java.lab10.threads;

import java.io.File;
import java.util.List;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import edu.java.lab10.AppConfig;
import edu.java.lab10.exception.PipelineAbortedException;
import edu.java.lab10.exception.StageFailedException;
import edu.java.lab10.xml.XmlStorage;

/**
 * Thread 2: serves the editing of the data. It waits until thread 1 has shown
 * the data, lets the user edit the table, waits until the user confirms the
 * end of the editing, and then writes the XML file for the report.
 * It starts the next stage only when the XML file is completely written,
 * so thread 3 never meets a half-written file.
 *
 * @author Beznogov A.V.
 * @version 6.0
 */
final class EditThread extends PipelineThread {
	EditThread(PipelineContext ctx) {
		super("Поток 2 (редактирование)", ctx);
	}

	@Override
	protected void work() throws InterruptedException, PipelineAbortedException, StageFailedException {
		say("жду загрузки данных");
		ctx.monitor().awaitStage(Stage.EDITING); // Sleep until thread 1 has finished
		say("данные загружены, жду конца редактирования");
		ctx.listener().onEditingStarted();
		ctx.monitor().awaitEditsConfirmed(); // Sleep until the user presses "Done"
		say("записываю " + AppConfig.DATA_FILE);
		List<String[]> rows = ctx.table().readRows();
		try {
			XmlStorage.write(rows, new File(AppConfig.DATA_FILE));
		} catch (ParserConfigurationException | TransformerException e) {
			throw new StageFailedException("Ошибка отчета", "Не удалось сформировать XML:\n" + e.getMessage());
		}
		say("XML-файл для отчета готов");
		ctx.monitor().advanceTo(Stage.BUILDING); // Wake up thread 3
	}
}
