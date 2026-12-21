package edu.java.post;

import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.table.*;
import edu.java.post.Registry.*;

/** Представление записей. Сортировка и фильтр не меняют номера объектов. */
final class RecordsTable extends JTable {
    /** Типы данных в порядке пунктов меню. */
    static final List<Class<? extends Entry>> TYPES = List.of(
            Subscription.class, Client.class, Carrier.class, Publication.class);
    private static final String[][] HEADERS = {
        {"№", "Клиент", "Адрес доставки", "Издание", "Почтальон", "Экз."},
        {"№", "ФИО клиента", "Адрес доставки"},
        {"№", "ФИО почтальона", "Участок"},
        {"№", "Название", "Вид"}
    };

    /** Настраивает выделение и заголовки. */
    RecordsTable() {
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setRowHeight(39);
        setSelectionBackground(new java.awt.Color(207, 228, 250));
        setSelectionForeground(Workspace.NAVY);
        getTableHeader().setPreferredSize(new java.awt.Dimension(0, 38));
        setFillsViewportHeight(true);
        setShowGrid(false);
    }

    /** Строит модель таблицы.
     * @param db открытые данные
     * @param tab раздел справочника или подписок
     */
    void showRows(Registry db, int tab) {
        var model = new DefaultTableModel(HEADERS[tab], 0) {
            public boolean isCellEditable(int r, int c) { return false; }
            public Class<?> getColumnClass(int c) {
                return c == 0 || c == 5 ? Integer.class : String.class;
            }
        };
        if (tab == 0) db.subscriptionRows().forEach(model::addRow);
        else for (Entry item : db.all(TYPES.get(tab))) {
            if (item instanceof Client c) model.addRow(new Object[]{c.id(), c.name(), c.address()});
            if (item instanceof Carrier p) model.addRow(new Object[]{p.id(), p.name(), p.district()});
            if (item instanceof Publication p) model.addRow(new Object[]{p.id(), p.title(), p.kind()});
        }
        setRowSorter(null);
        setModel(model);
        setRowSorter(new TableRowSorter<>(model));
        int[] widths = tab == 0 ? new int[]{48, 148, 246, 165, 165, 55} : new int[]{70, 350, 465};
        for (int i = 0; i < widths.length; i++) getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
    }

    /** Ищет буквальное вхождение без учёта регистра.
     * @param query искомая строка
     */
    void filter(String query) {
        var sorter = (TableRowSorter<?>) getRowSorter();
        if (sorter != null) sorter.setRowFilter(RowFilter.regexFilter("(?iu)" + Pattern.quote(query.strip())));
    }

    /** Определяет выделенную строку с учётом сортировки.
     * @param db рабочий реестр
     * @return объект из текущего реестра
     */
    Entry selected(Registry db) {
        int index = getSelectedRow();
        if (index < 0) throw new DataException("Выберите строку в таблице.");
        return db.get((Integer) getValueAt(index, 0), Entry.class);
    }
}
