package edu.java.post;

/** Операция с данными отклонена. Сообщение предназначено для оператора. */
public class DataException extends IllegalArgumentException {
    /** Ошибка проверки данных.
     * @param message причина отказа и способ исправления */
    public DataException(String message) { super(message); }

    /** Ошибка выполнения SQL.
     * @param cause исключение драйвера с подробностями для журнала */
    DataException(java.sql.SQLException cause) {
        super("Ошибка базы данных. Проверьте журнал приложения.", cause);
        Audit.failure("Ошибка JDBC, SQLState " + cause.getSQLState(), cause);
    }
}
