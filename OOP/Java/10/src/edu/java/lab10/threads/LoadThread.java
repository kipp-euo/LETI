package edu.java.lab10.threads;

import java.io.IOException;
import java.util.List;
import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.SAXException;
import edu.java.lab10.exception.InvalidXmlStructureException;
import edu.java.lab10.exception.StageFailedException;
import edu.java.lab10.xml.XmlStorage;

/**
 * Thread 1: loads the data from the XML file into the table on the screen.
 * It starts the next stage only when the data are shown.
 *
 * @author Beznogov A.V.
 * @version 6.0
 */
final class LoadThread extends PipelineThread {
	private static final String ERROR_TITLE = "Ошибка загрузки";

	LoadThread(PipelineContext ctx) {
		super("Поток 1 (загрузка)", ctx);
	}

	@Override
	protected void work() throws InterruptedException, StageFailedException {
		say("читаю файл " + ctx.source().getName());
		List<String[]> rows;
		try {
			rows = XmlStorage.read(ctx.source());
		} catch (SAXException e) {
			throw new StageFailedException(ERROR_TITLE, "Файл не является корректным XML:\n" + e.getMessage());
		} catch (IOException e) {
			throw new StageFailedException(ERROR_TITLE, "Не удалось прочитать файл:\n" + e.getMessage());
		} catch (ParserConfigurationException | InvalidXmlStructureException e) {
			throw new StageFailedException(ERROR_TITLE, e.getMessage());
		}
		pause();
		ctx.table().showRows(rows);
		say("данные показаны в таблице, строк: " + rows.size());
		ctx.monitor().advanceTo(Stage.EDITING); // Wake up thread 2
	}
}
