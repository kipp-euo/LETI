package edu.java.post;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import java.nio.file.*;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import edu.java.post.Registry.*;
import edu.java.post.Exporter.Format;

public class ReportsTest extends Fixture {
    @Test public void deliveryCounts() {
        var report = db.reports().delivery();
        assertEquals(8, report.total());
        assertEquals(3, report.sections().size());
        var first = report.sections().get(0);
        assertEquals(2, first.addresses());
        assertEquals(4, first.rows().size());
        assertEquals(5, first.copies());
    }
    @Test public void stock() {
        var stock = db.reports().stock();
        assertEquals(8, stock.total());
        assertEquals(List.of(10,"Журнал","Наука и жизнь",2L,3L), stock.sections().get(0).rows().get(1));
    }
    @Test public void exactSubscribers() {
        var report = db.reports().subscribers(db.get(10, Publication.class));
        assertEquals(3, report.total());
        assertEquals(List.of("Иванов И. И.","Петров П. С."),
                report.sections().get(0).rows().stream().map(r -> r.get(0)).toList());
    }
    @Test public void noOrders() {
        db.put(new Publication(21,"АиФ",Kind.Газета));
        db.put(new Carrier(22,"Смирнов А. В.","4"));
        assertEquals(0, db.reports().subscribers(db.get(21,Publication.class)).total());
        assertEquals(0, db.reports().delivery().sections().get(3).copies());
        assertEquals(0L, db.reports().stock().sections().get(0).rows().get(5).get(4));
    }
    @Test public void snapshots() {
        var old = db.reports().delivery();
        db.put(new Subscription(19,1,10,6,3));
        assertEquals(8, old.total());
        assertEquals(9, db.reports().delivery().total());
        assertEquals(9, db.reports().stock().total());
    }
    @Test public void sameAddressTwoClients() {
        db.put(new Client(3,"Сидорова",db.get(1,Client.class).address()));
        assertEquals(1, db.reports().delivery().sections().get(0).addresses());
    }
    @Test public void largeTotal() {
        db.put(new Subscription(19,1,10,6,Integer.MAX_VALUE));
        assertEquals(Integer.MAX_VALUE + 6L, db.reports().stock().total());
    }
    @Test public void htmlEscaping() {
        db.put(new Client(1,"<А & Б>","Дом"));
        assertTrue(Exporter.html(db.reports().delivery()).contains("&lt;А &amp; Б&gt;"));
    }
    private Path export(Format format) throws Exception {
        Path path = temp.getRoot().toPath().resolve("test." + format.extension());
        format.save(db.reports().delivery(), path);
        return path;
    }
    @Test public void pdfText() throws Exception {
        try (var reader = new PdfReader(Files.readAllBytes(export(Format.PDF)))) {
            String text = new PdfTextExtractor(reader).getTextFromPage(1);
            assertTrue(text.contains("Смирнов"));
            assertTrue(text.contains("Всего экземпляров — 8"));
        }
    }
    @Test public void htmlFile() throws Exception {
        assertTrue(Files.readString(export(Format.HTML)).contains("Всего экземпляров — 8"));
    }
    @Test public void jsonTotals() throws Exception {
        var root = new ObjectMapper().readTree(export(Format.JSON).toFile());
        assertEquals(8, root.path("total").asLong());
        assertEquals(5, root.at("/report/sections/0/copies").asLong());
    }
    @Test public void csvQuotingAndSum() throws Exception {
        db.put(new Client(1,"=А;\"Б\"","Дом"));
        var lines = Files.readAllLines(export(Format.CSV));
        assertEquals(8, lines.size());
        assertTrue(lines.stream().anyMatch(s -> s.contains("'=А;\"\"Б\"\"")));
        assertEquals(8, lines.stream().skip(1).mapToInt(line -> Integer.parseInt(
                line.substring(line.lastIndexOf(';')+1).replace("\"",""))).sum());
    }
    @Test public void multiPagePdf() throws Exception {
        for (int id=21; id<221; id+=2) {
            db.put(new Client(id,"Читатель " + id,"Дом " + id));
            db.put(new Subscription(id+1,id,9,6,2));
        }
        try (var reader = new PdfReader(Files.readAllBytes(export(Format.PDF)))) {
            assertTrue(reader.getNumberOfPages() > 1);
            assertTrue(new PdfTextExtractor(reader).getTextFromPage(reader.getNumberOfPages())
                    .contains("Всего экземпляров — 208"));
        }
    }
}
