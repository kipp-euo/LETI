package edu.java.post;

import java.sql.*;
import java.util.*;

/** Изолированная база H2 одного открытого документа. Закрывается вместе с реестром. */
final class Database implements AutoCloseable {
    private final Connection connection;

    /** Создаёт схему, ограничения и представление общих номеров. */
    Database() {
        try {
            connection = DriverManager.getConnection("jdbc:h2:mem:");
        } catch (SQLException e) {
            throw new DataException(e);
        }
        try (Statement sql = connection.createStatement()) {
            sql.execute("CREATE TABLE clients(id INT PRIMARY KEY, name VARCHAR NOT NULL, address VARCHAR NOT NULL)");
            sql.execute("CREATE TABLE carriers(id INT PRIMARY KEY, name VARCHAR NOT NULL, district VARCHAR NOT NULL)");
            sql.execute("""
                CREATE TABLE publications(id INT PRIMARY KEY, title VARCHAR NOT NULL,
                    kind VARCHAR NOT NULL CHECK(kind IN ('Газета','Журнал')))
                """);
            sql.execute("""
                CREATE TABLE subscriptions(
                    id INT PRIMARY KEY,
                    client INT NOT NULL REFERENCES clients(id),
                    publication INT NOT NULL REFERENCES publications(id),
                    carrier INT NOT NULL REFERENCES carriers(id),
                    copies INT NOT NULL CHECK(copies > 0),
                    UNIQUE(client, publication))
                """);
            sql.execute("""
                CREATE VIEW ids AS
                SELECT id, 'clients' AS source FROM clients UNION ALL
                SELECT id, 'carriers' FROM carriers UNION ALL
                SELECT id, 'publications' FROM publications UNION ALL
                SELECT id, 'subscriptions' FROM subscriptions
                """);
        } catch (SQLException e) {
            close();
            throw new DataException(e);
        }
    }

    /** Преобразование строки результата в объект.
     * @param <T> тип результата
     */
    @FunctionalInterface
    interface Mapper<T> {
        /** Читает текущую строку.
         * @param row курсор
         * @return объект
         * @throws SQLException при ошибке чтения столбца
         */
        T read(ResultSet row) throws SQLException;
    }

    private void bind(PreparedStatement statement, Object[] args) throws SQLException {
        for (int i = 0; i < args.length; i++) statement.setObject(i + 1, args[i]);
    }

    /** Выполняет параметризованный запрос.
     * @param sql текст SELECT
     * @param mapper преобразователь строки
     * @param args значения параметров
     * @param <T> тип строки
     * @return список результатов
     */
    <T> List<T> query(String sql, Mapper<T> mapper, Object... args) {
        try (var statement = connection.prepareStatement(sql)) {
            bind(statement, args);
            try (var rows = statement.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rows.next()) result.add(mapper.read(rows));
                return List.copyOf(result);
            }
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }

    /** Выполняет команду изменения данных.
     * @param sql команда
     * @param args значения параметров
     */
    void update(String sql, Object... args) {
        try (var statement = connection.prepareStatement(sql)) {
            bind(statement, args);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }

    @Override public void close() {
        try { connection.close(); }
        catch (SQLException e) { Audit.failure("Закрытие базы", e); }
    }
}
