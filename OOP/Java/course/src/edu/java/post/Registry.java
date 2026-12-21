package edu.java.post;

import java.util.*;

/** Справочники отделения и действующие подписки. Идентификаторы общие для всех таблиц. */
public final class Registry implements AutoCloseable {
    /** Открывает пустую базу одного отделения. */
    public Registry() {}

    /** Объект отделения с общим идентификатором. */
    public sealed interface Entry permits Client, Carrier, Publication, Subscription {
        /** Возвращает общий ключ.
         * @return номер записи
         */
        int id();
    }

    /** Получатель и полный адрес доставки.
     * @param id номер
     * @param name ФИО клиента
     * @param address адрес доставки
     */
    public record Client(int id, String name, String address) implements Entry {
        /** Проверяет имя и адрес. */
        public Client {
            name = required(name);
            address = required(address);
        }
        public String toString() { return name + " · " + address + " №" + id; }
    }

    /** Почтальон и закреплённый участок.
     * @param id номер
     * @param name ФИО почтальона
     * @param district участок
     */
    public record Carrier(int id, String name, String district) implements Entry {
        /** Проверяет имя и участок. */
        public Carrier {
            name = required(name);
            district = required(district);
        }
        public String toString() { return name + " · " + district + " №" + id; }
    }

    /** Вид периодического издания. */
    public enum Kind {
        /** Газетное издание. */
        Газета,
        /** Журнальное издание. */
        Журнал
    }

    /** Издание в номенклатуре отделения.
     * @param id номер
     * @param title название
     * @param kind вид
     */
    public record Publication(int id, String title, Kind kind) implements Entry {
        /** Проверяет вид и название. */
        public Publication {
            title = required(title);
            Objects.requireNonNull(kind);
        }
        public String toString() { return kind + " «" + title + "» №" + id; }
    }

    /** Количество экземпляров одного издания для одного клиента.
     * @param id номер
     * @param client клиент
     * @param publication издание
     * @param carrier почтальон
     * @param copies экземпляры на выпуск
     */
    public record Subscription(int id, int client, int publication, int carrier, int copies)
            implements Entry {
        /** Проверяет положительность количества. */
        public Subscription {
            if (copies < 1) throw new DataException("Число экземпляров должно быть положительным.");
        }
    }

    private final Database db = new Database();
    private final Map<Class<? extends Entry>, TableDao<?>> tables = Map.of(
        Client.class, new TableDao<>(db, "clients", Client.class,
            r -> new Client(r.getInt(1), r.getString(2), r.getString(3)),
            c -> new Object[]{c.id(), c.name(), c.address()}),
        Carrier.class, new TableDao<>(db, "carriers", Carrier.class,
            r -> new Carrier(r.getInt(1), r.getString(2), r.getString(3)),
            c -> new Object[]{c.id(), c.name(), c.district()}),
        Publication.class, new TableDao<>(db, "publications", Publication.class,
            r -> new Publication(r.getInt(1), r.getString(2), Kind.valueOf(r.getString(3))),
            p -> new Object[]{p.id(), p.title(), p.kind().name()}),
        Subscription.class, new TableDao<>(db, "subscriptions", Subscription.class,
            r -> new Subscription(r.getInt(1), r.getInt(2), r.getInt(3), r.getInt(4), r.getInt(5)),
            s -> new Object[]{s.id(), s.client(), s.publication(), s.carrier(), s.copies()})
    );

    /** Создаёт объект для получения справок.
     * @return запросы к текущему состоянию четырёх таблиц */
    public Reports reports() { return new Reports(db); }

    /** Одна выборка всех подписок с раскрытыми внешними ключами.
     * @return данные для строк таблицы */
    List<Object[]> subscriptionRows() {
        return db.query("""
            SELECT s.id,c.name,c.address,b.title,p.name,s.copies FROM subscriptions s
            JOIN clients c ON c.id=s.client JOIN publications b ON b.id=s.publication
            JOIN carriers p ON p.id=s.carrier ORDER BY s.id
            """, r -> new Object[]{r.getInt(1), r.getString(2), r.getString(3),
                    r.getString(4), r.getString(5), r.getInt(6)});
    }

    private static String required(String value) {
        if (value == null || value.isBlank()) throw new DataException("Заполните все поля.");
        return value.strip();
    }

    /** Вычисляет номер для новой карточки.
     * @return следующий свободный номер среди всех таблиц */
    public int nextId() {
        return db.query("SELECT COALESCE(MAX(id),0) FROM ids", r -> r.getInt(1)).get(0) + 1;
    }

    /**
     * Возвращает записи указанной таблицы.
     * @param type тип справочника или подписки
     * @param <T> тип записи
     * @return строки по возрастанию номера
     */
    public <T extends Entry> List<T> all(Class<T> type) {
        return tables.get(type).all().stream().map(type::cast).toList();
    }

    private TableDao<?> owner(int id) {
        var names = db.query("SELECT source FROM ids WHERE id=?", r -> r.getString(1), id);
        return tables.values().stream().filter(t -> names.contains(t.name)).findFirst().orElse(null);
    }

    /**
     * Находит запись с проверкой типа ссылки.
     * @param id номер записи
     * @param type требуемый тип
     * @param <T> тип результата
     * @return найденная запись
     * @throws DataException при отсутствии или несовпадении типа
     */
    public <T extends Entry> T get(int id, Class<T> type) {
        TableDao<?> dao = owner(id);
        if (dao == null || (type != Entry.class && dao != tables.get(type)))
            throw new DataException("Не найдена связанная запись №" + id);
        return type.cast(dao.get(id));
    }

    /**
     * Добавляет запись или заменяет её после проверки ссылок и уникальности.
     * @param item новая версия записи
     * @throws DataException если номер занят другим типом или подписка некорректна
     */
    public void put(Entry item) {
        int id = item.id();
        var dao = tables.get(item.getClass());
        var previous = owner(id);
        if (id <= 0 || id == Integer.MAX_VALUE || (previous != null && previous != dao))
            throw new DataException("Недопустимый номер записи.");
        if (item instanceof Subscription s) {
            get(s.client(), Client.class);
            get(s.publication(), Publication.class);
            get(s.carrier(), Carrier.class);
            if (!db.query("SELECT id FROM subscriptions WHERE client=? AND publication=? AND id<>?",
                    r -> r.getInt(1), s.client(), s.publication(), id).isEmpty())
                throw new DataException("Подписка уже есть. Измените количество экземпляров.");
        }
        dao.save(item);
        Audit.info((previous == null ? "Добавление " : "Изменение ") + dao.name + " №" + id);
    }

    /**
     * Удаляет запись без каскадного удаления подписок.
     * @param id номер записи
     * @throws DataException если запись отсутствует или используется
     */
    public void remove(int id) {
        var dao = owner(id);
        if (dao == null) throw new DataException("Нет записи №" + id);
        var used = db.query("SELECT id FROM subscriptions WHERE ? IN (client,publication,carrier) ORDER BY id",
                r -> r.getInt(1), id);
        if (!used.isEmpty()) throw new DataException("Запись используется в подписке №" + used.get(0));
        dao.delete(id);
        Audit.info("Удаление " + dao.name + " №" + id);
    }

    /** Освобождает соединение и временные таблицы документа. */
    @Override public void close() { db.close(); }
}
