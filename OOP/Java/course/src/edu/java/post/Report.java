package edu.java.post;

import java.util.List;

/**
 * Снимок результата SQL-запроса, общий для экрана и файлов экспорта.
 * @param title заголовок
 * @param columns подписи столбцов, последний столбец содержит количество
 * @param sections группы строк
 */
public record Report(String title, List<String> columns, List<Section> sections) {
    /** Группа одного почтальона или сводная таблица отделения.
     * @param heading заголовок группы
     * @param rows строки
     * @param addresses уникальные адреса или −1 для справки
     * @param copies число экземпляров
     */
    public record Section(String heading, List<List<Object>> rows, long addresses, long copies) {
        /** Формирует итоги группы.
         * @return подпись, учитывающая вид отчёта */
        public String summary() {
            String route = addresses < 0 ? "" : "Адресов — " + addresses
                    + " · Подписок — " + rows.size() + " · ";
            return route + "Экземпляров — " + copies;
        }
    }

    /** Складывает тиражи всех групп.
     * @return число экземпляров во всех группах */
    public long total() { return sections.stream().mapToLong(Section::copies).sum(); }
}
