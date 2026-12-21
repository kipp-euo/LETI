package edu.java.post;

import java.util.*;
import java.util.function.Function;
import edu.java.post.Registry.Entry;

/**
 * Доступ к одной таблице. Имена таблиц задаются программой, значения передаются параметрами.
 * @param <T> тип объекта предметной области
 */
final class TableDao<T extends Entry> {
    /** Имя таблицы в схеме H2. */
    final String name;
    private final Database db;
    private final Class<T> type;
    private final Database.Mapper<T> reader;
    private final Function<T, Object[]> fields;

    /** Настраивает отображение объектов на таблицу.
     * @param db база
     * @param name имя таблицы
     * @param type тип записи
     * @param reader чтение столбцов
     * @param fields извлечение значений
     */
    TableDao(Database db, String name, Class<T> type, Database.Mapper<T> reader,
             Function<T, Object[]> fields) {
        this.db = db;
        this.name = name;
        this.type = type;
        this.reader = reader;
        this.fields = fields;
    }

    /** Читает таблицу в порядке номеров.
     * @return записи
     */
    List<T> all() { return db.query("SELECT * FROM " + name + " ORDER BY id", reader); }

    /** Читает существующую запись.
     * @param id ключ
     * @return объект
     */
    T get(int id) {
        return db.query("SELECT * FROM " + name + " WHERE id=?", reader, id).get(0);
    }

    /** Обновляет существующий номер либо добавляет новую строку одним запросом.
     * @param item проверенная запись */
    void save(Entry item) {
        Object[] values = fields.apply(type.cast(item));
        String places = String.join(",", Collections.nCopies(values.length, "?"));
        db.update("MERGE INTO " + name + " KEY(id) VALUES (" + places + ")", values);
    }

    /** Удаляет строку по ключу.
     * @param id номер записи
     */
    void delete(int id) { db.update("DELETE FROM " + name + " WHERE id=?", id); }
}
