package edu.java.post;

import java.io.IOException;
import java.nio.file.*;
import org.junit.Test;
import static org.junit.Assert.*;
import edu.java.post.Registry.*;

public class XmlStoreTest extends Fixture {
    @Test public void roundTrip() throws Exception {
        db.put(new Client(1,"А & Б","Дом <2>"));
        Path path = temp.newFile().toPath();
        XmlStore.write(path,db);
        try (Registry saved = XmlStore.read(path)) {
            for (var type : RecordsTable.TYPES) assertEquals(db.all(type), saved.all(type));
            assertEquals(db.reports().delivery(), saved.reports().delivery());
        }
    }
    @Test public void emptyRegistry() throws Exception {
        Path path = temp.newFile().toPath();
        try (var blank = new Registry()) { XmlStore.write(path, blank); }
        try (var saved = XmlStore.read(path)) { assertEquals(1, saved.nextId()); }
    }
    private void invalid(String xml) throws IOException {
        var file = Files.writeString(temp.newFile().toPath(), xml);
        assertThrows(IOException.class, () -> XmlStore.read(file));
        assertEquals(8,db.reports().delivery().total());
    }
    @Test public void wrongRoot() throws IOException { invalid("<subscriptions/>"); }
    @Test public void wrongVersion() throws IOException { invalid("<post version='2'/>"); }
    @Test public void unknownElement() throws IOException { invalid("<post version='1'><book id='2'/></post>"); }
    @Test public void missingReference() throws IOException {
        invalid("<post version='1'><subscription id='1' client='2' carrier='3' publication='4' copies='1'/></post>");
    }
    @Test public void duplicateId() throws IOException {
        invalid("<post version='1'><client id='1' name='A' address='B'/><carrier id='1' name='C' district='D'/></post>");
    }
    @Test public void absentFile() {
        assertThrows(IOException.class, () -> XmlStore.read(temp.getRoot().toPath().resolve("missing")));
    }
}
