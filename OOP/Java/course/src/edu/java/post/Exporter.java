package edu.java.post;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import com.fasterxml.jackson.databind.ObjectMapper;

/** Стратегия сериализации отчёта. Выбор формата не меняет запросы к базе. */
@FunctionalInterface
public interface Exporter {
    /**
     * Записывает отчёт в поток, переданный вызывающей стороной.
     * @param report готовые данные
     * @param out выходной поток
     * @throws IOException при ошибке записи
     */
    void write(Report report, OutputStream out) throws IOException;

    /** Доступные в форме форматы и соответствующие реализации. */
    enum Format {
        /** Документ для печати. */
        PDF(new PdfExporter()),
        /** Страница для браузера. */
        HTML((report, out) -> out.write(html(report).getBytes(StandardCharsets.UTF_8))),
        /** Структурированные данные с итогами. */
        JSON((report, out) -> new ObjectMapper().writerWithDefaultPrettyPrinter()
                .writeValue(out, Map.of("report", report, "total", report.total()))),
        /** Таблица с разделителями для электронных таблиц. */
        CSV(Exporter::csv);

        private final Exporter writer;
        Format(Exporter writer) { this.writer = writer; }

        /** Определяет суффикс по формату.
         * @return расширение файла без точки */
        public String extension() { return name().toLowerCase(Locale.ROOT); }

        /**
         * Безопасно заменяет файл после завершения экспорта.
         * @param report снимок отчёта
         * @param file путь назначения
         * @throws IOException при ошибке записи
         */
        public void save(Report report, Path file) throws IOException {
            Path tmp = Files.createTempFile(file.toAbsolutePath().getParent(), "report-", ".tmp");
            try {
                try (var out = Files.newOutputStream(tmp)) { writer.write(report, out); }
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
                Audit.info("Экспорт " + name() + ", экземпляров " + report.total());
            } finally { Files.deleteIfExists(tmp); }
        }
    }

    private static String escape(Object value) {
        return value.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String row(List<?> cells, String color) {
        return cells.stream().map(cell -> "<td>" + escape(cell) + "</td>")
                .collect(Collectors.joining("", "<tr bgcolor='" + color + "'>", "</tr>\n"));
    }

    /** Формирует страницу с секциями и итогами.
     * @param report данные для просмотра
     * @return самостоятельный HTML-документ */
    static String html(Report report) {
        String title = escape(report.title());
        var body = new StringBuilder("<html><head><meta charset='utf-8'><title>" + title
                + "</title></head><body style='font-family:sans-serif;color:#173556'><h2>" + title + "</h2>");
        for (var group : report.sections()) {
            if (!group.heading().isEmpty()) body.append("<h3>").append(escape(group.heading())).append("</h3>");
            body.append("<table width='100%' cellpadding='6' cellspacing='0'>")
                    .append(row(report.columns(), "#d5e8f4"));
            int i = 0;
            for (var cells : group.rows()) body.append(row(cells, i++ % 2 == 0 ? "#f0f6fa" : "#ffffff"));
            body.append("</table>");
            if (group.addresses() >= 0)
                body.append("<p style='color:#06685f'><b>").append(group.summary()).append("</b></p>");
        }
        return body + "<hr><b>Всего экземпляров — " + report.total() + "</b></body></html>";
    }

    private static String quote(Object value) {
        String text = value.toString();
        if (value instanceof String && text.stripLeading().matches("(?s)^[=+@-].*")) text = "'" + text;
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    private static String csvLine(List<?> cells) {
        return cells.stream().map(Exporter::quote).collect(Collectors.joining(";", "", "\r\n"));
    }

    private static void csv(Report report, OutputStream out) throws IOException {
        var writer = new BufferedWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8));
        writer.write("\ufeff\"Отчёт\";\"Группа\";" + csvLine(report.columns()));
        for (var group : report.sections()) {
            String prefix = quote(report.title()) + ";" + quote(group.heading()) + ";";
            for (var cells : group.rows()) writer.write(prefix + csvLine(cells));
            if (group.rows().isEmpty()) {
                var empty = new ArrayList<>(Collections.nCopies(report.columns().size(), ""));
                empty.set(empty.size() - 1, "0");
                writer.write(prefix + csvLine(empty));
            }
        }
        writer.flush();
    }
}
