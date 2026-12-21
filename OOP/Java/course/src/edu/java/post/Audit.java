package edu.java.post;

import java.io.IOException;
import java.nio.file.*;
import java.util.logging.*;

/** Журнал операций без ФИО, адресов и содержимого полей. */
final class Audit {
    private static final Logger LOG = Logger.getLogger("edu.java.post");
    private Audit() {}

    /** Устанавливает три сменяемых файла по 512 КиБ. */
    static void start() {
        try {
            Files.createDirectories(Path.of("logs"));
            var file = new FileHandler("logs/post-%g.log", 512 * 1024, 3, true);
            file.setEncoding("UTF-8");
            file.setFormatter(new SimpleFormatter());
            LOG.addHandler(file);
            LOG.setUseParentHandlers(false);
        } catch (IOException e) {
            failure("Недоступен журнал, используется консоль", e);
        }
        info("Запуск приложения");
    }

    /** Регистрирует штатное событие.
     * @param event наименование операции
     */
    static void info(String event) { LOG.info(event); }
    /** Регистрирует отказ без содержимого карточки.
     * @param event этап
     * @param reason причина
     */
    static void failure(String event, Throwable reason) {
        LOG.warning(event + " (" + reason.getClass().getSimpleName() + ")");
    }
}
