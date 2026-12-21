package edu.java.post;

import java.nio.file.*;
import java.util.logging.*;
import org.junit.*;
import org.junit.rules.TemporaryFolder;

/** Каждый тест получает независимое отделение и временный каталог. */
public abstract class Fixture {
    @Rule public TemporaryFolder temp = new TemporaryFolder();
    protected Registry db;
    private static final Logger LOG = Logger.getLogger("edu.java.post");
    private Level level;

    @Before public void open() throws Exception {
        level = LOG.getLevel();
        LOG.setLevel(Level.OFF);
        db = XmlStore.read(Path.of("example.xml"));
    }

    @After public void close() {
        if (db != null) db.close();
        LOG.setLevel(level);
    }
}
