import edu.java.lab10.threads.*;
import java.util.List;
import java.io.File;
import java.util.concurrent.*;

/** Проверка конвейера без диалоговых окон. */
public class Scenario implements TableGateway, PipelineListener {
    private List<String[]> rows;
    private ReportPipeline pipeline;
    private final CountDownLatch done = new CountDownLatch(1);
    private int errors;
    private boolean ready;

    public void showRows(List<String[]> data) { rows = data; }
    public List<String[]> readRows() { return rows; }
    public void onStatus(String text) {}
    public void onEditingStarted() { pipeline.finishEditing(); }
    public void onError(String title, String message) { errors++; }
    public void onReportReady(File file) { ready = file.length() > 0; }
    public void onFinished() { done.countDown(); }

    private void check(String path, boolean valid) throws Exception {
        pipeline = new ReportPipeline(new File(path), this, this);
        pipeline.start();
        if (!done.await(30, TimeUnit.SECONDS) || ready != valid
                || errors != (valid ? 0 : 1) || (valid && rows.size() != 5))
            throw new AssertionError(path);
    }

    public static void main(String[] args) throws Exception {
        new Scenario().check("default.xml", true);
        new Scenario().check("missing.xml", false);
    }
}
