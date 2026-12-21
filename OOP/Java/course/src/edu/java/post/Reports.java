package edu.java.post;

import java.util.*;
import edu.java.post.Registry.Publication;
import edu.java.post.Report.Section;

/** DAO отчётов. Соединения и группировки выполняет H2 по данным текущего документа. */
public final class Reports {
    private final Database db;

    /** Подключает запросы к документу.
     * @param db открытая база
     */
    Reports(Database db) { this.db = db; }

    private Report single(String title, List<String> columns, List<List<Object>> rows) {
        long copies = rows.stream().mapToLong(r -> ((Number) r.get(r.size() - 1)).longValue()).sum();
        return new Report(title, columns, List.of(new Section("", rows, -1, copies)));
    }

    /**
     * Находит получателей одного издания.
     * @param publication выбранное издание, поиск ведётся по номеру
     * @return адреса подписчиков и число экземпляров
     */
    public Report subscribers(Publication publication) {
        List<List<Object>> rows = db.query("""
            SELECT c.name, c.address, p.name, s.copies
            FROM subscriptions s JOIN clients c ON c.id=s.client
            JOIN carriers p ON p.id=s.carrier
            WHERE s.publication=? ORDER BY c.name,c.id
            """, r -> List.of(r.getString(1), r.getString(2), r.getString(3), r.getInt(4)),
            publication.id());
        return single("Подписчики · " + publication,
                List.of("Клиент", "Адрес", "Почтальон", "Экз."), rows);
    }

    /** Считает поступление на один выпуск.
     * @return номенклатура с нулевыми значениями для изданий без подписчиков */
    public Report stock() {
        List<List<Object>> rows = db.query("""
            SELECT b.id,b.kind,b.title,COUNT(s.client),COALESCE(SUM(s.copies),0)
            FROM publications b LEFT JOIN subscriptions s ON s.publication=b.id
            GROUP BY b.id,b.kind,b.title ORDER BY b.id
            """, r -> List.of(r.getInt(1), r.getString(2), r.getString(3), r.getLong(4), r.getLong(5)));
        return single("Поступление на один выпуск",
                List.of("№", "Вид", "Название", "Клиенты", "Экз."), rows);
    }

    private record Route(int id, String label, long stops, long copies) {}
    private record Delivery(int carrier, List<Object> cells) {}

    /**
     * Считает уникальные адреса и суммарный тираж на каждом участке.
     * Второй запрос раскрывает состав доставки без дополнительных обращений для каждой строки.
     * @return маршрутные листы всех почтальонов, включая свободных
     */
    public Report delivery() {
        var routes = db.query("""
            SELECT p.id,p.name,p.district,COUNT(DISTINCT c.address),COALESCE(SUM(s.copies),0)
            FROM carriers p LEFT JOIN subscriptions s ON s.carrier=p.id
            LEFT JOIN clients c ON c.id=s.client
            GROUP BY p.id,p.name,p.district ORDER BY p.id
            """, r -> new Route(r.getInt(1), r.getString(2) + " · " + r.getString(3)
                    + " · №" + r.getInt(1), r.getLong(4), r.getLong(5)));
        var details = db.query("""
            SELECT s.carrier,c.address,c.name,b.title,s.copies
            FROM subscriptions s JOIN clients c ON s.client=c.id
            JOIN publications b ON s.publication=b.id
            ORDER BY s.carrier,c.address,c.id,s.id
            """, r -> new Delivery(r.getInt(1),
                    List.of(r.getString(2), r.getString(3), r.getString(4), r.getInt(5))));
        Map<Integer, List<List<Object>>> grouped = new HashMap<>();
        for (var item : details)
            grouped.computeIfAbsent(item.carrier(), k -> new ArrayList<>()).add(item.cells());
        var sections = routes.stream().map(route -> new Section(route.label(),
                List.copyOf(grouped.getOrDefault(route.id(), List.of())), route.stops(), route.copies())).toList();
        return new Report("Доставка за один выпуск",
                List.of("Адрес", "Клиент", "Издание", "Экз."), sections);
    }
}
