package edu.java.post;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import java.awt.Color;
import java.io.*;

/** Формирует многостраничный PDF с кириллическим шрифтом и повторяемой шапкой. */
final class PdfExporter implements Exporter {
    /** Создаёт стратегию экспорта для печати. */
    PdfExporter() {}

    private static Font font(int size, boolean bold) throws IOException {
        String path = "/net/sf/jasperreports/fonts/dejavu/DejaVuSans" + (bold ? "-Bold" : "") + ".ttf";
        try (var in = PdfExporter.class.getResourceAsStream(path)) {
            if (in == null) throw new IOException("Отсутствует шрифт DejaVu Sans.");
            var face = BaseFont.createFont(path, BaseFont.IDENTITY_H, true, true, in.readAllBytes(), null);
            return new Font(face, size, Font.NORMAL, new Color(20, 54, 85));
        }
    }

    private static PdfPCell cell(Object value, Font font, Color shade) {
        var result = new PdfPCell(new Phrase(value.toString(), font));
        result.setBackgroundColor(shade);
        result.setBorderColor(Color.WHITE);
        result.setPadding(6);
        return result;
    }

    @Override public void write(Report report, OutputStream out) throws IOException {
        var doc = new Document(PageSize.A4, 36, 36, 42, 42);
        var normal = font(10, false);
        var label = font(10, true);
        try {
            var pdf = PdfWriter.getInstance(doc, out);
            pdf.setCloseStream(false);
            doc.open();
            doc.add(new Paragraph(report.title(), font(16, true)));
            for (var group : report.sections()) {
                int n = report.columns().size();
                var table = new PdfPTable(n);
                table.setWidthPercentage(100);
                table.setSpacingBefore(16);
                table.setWidths(n == 5 ? new int[]{10, 18, 38, 21, 13} : new int[]{32, 31, 26, 11});
                if (!group.heading().isEmpty()) {
                    var title = cell(group.heading(), label, Color.WHITE);
                    title.setColspan(n);
                    table.addCell(title);
                }
                for (String column : report.columns()) table.addCell(cell(column, label, new Color(213,232,244)));
                table.setHeaderRows(table.size());
                for (var row : group.rows())
                    for (var field : row) table.addCell(cell(field, normal, new Color(242,246,250)));
                var sum = cell(group.summary(), label, new Color(219,242,235));
                sum.setColspan(n);
                table.addCell(sum);
                doc.add(table);
            }
            doc.add(new Paragraph("Всего экземпляров — " + report.total(), font(12, true)));
        } catch (DocumentException e) {
            throw new IOException("Не удалось сформировать PDF.", e);
        } finally { doc.close(); }
    }
}
