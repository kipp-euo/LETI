package edu.java.post;

import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.nio.file.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import edu.java.post.Registry.*;
import static javax.swing.JOptionPane.*;

/** Контроллер рабочей формы. Одна форма управляет одним открытым документом. */
public final class PostWorker extends JPanel {
    /** Активный документ. */
    private Registry db;
    /** Есть несохранённые изменения. */
    private boolean dirty;
    /** Название открытого файла. */
    private String filename;
    /** Индекс текущего представления. */
    private int tab;
    /** Область навигации. */
    private final Workspace ui = new Workspace(this::navigate);
    /** Строки активной таблицы. */
    final RecordsTable table = new RecordsTable();
    /** Строка фильтра. */
    final JTextField search = new JTextField(17);
    /** Выбор издания для справки. */
    final JComboBox<Publication> selection = new JComboBox<>();
    /** Формат экспорта. */
    private final JComboBox<Exporter.Format> format = new JComboBox<>(Exporter.Format.values());
    /** Строка состояния. */
    private final JLabel status = new JLabel();
    /** Прокрутка таблицы или отчёта. */
    private final JScrollPane scroll = new JScrollPane();
    /** Область просмотра HTML. */
    private final JEditorPane page = new JEditorPane("text/html", "");
    /** Выгрузка текущего отчёта. */
    private final JButton export = action("Экспорт", () -> save(true));
    /** Результат последнего запроса. */
    private Report current;

    /** Создаёт представление реестра.
     * @param data открытый реестр
     * @param source подпись документа
     */
    PostWorker(Registry data, String source) {
        super(new BorderLayout());
        db = data;
        filename = source;
        add(ui.menu, BorderLayout.WEST);
        var files = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        files.add(action("Новый", () -> load(true)));
        files.add(action("Открыть XML", () -> load(false)));
        files.add(action("Сохранить как…", () -> save(false)));
        var title = new JPanel(new BorderLayout());
        title.add(ui.heading, BorderLayout.WEST);
        title.add(files, BorderLayout.EAST);
        var top = new JPanel(new BorderLayout(0, 12));
        top.add(title, BorderLayout.NORTH);
        top.add(ui.tools, BorderLayout.CENTER);
        var content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(new EmptyBorder(20, 20, 16, 20));
        content.add(top, BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);
        status.setForeground(Workspace.NAVY);
        content.add(status, BorderLayout.SOUTH);
        add(content, BorderLayout.CENTER);
        page.setEditable(false);
        page.setMargin(new Insets(2, 16, 8, 16));
        selection.addActionListener(e -> { if (tab == 4) report(); });
        search.putClientProperty("JTextField.placeholderText", "Поиск по таблице");
        search.putClientProperty("JTextField.showClearButton", true);
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void insertUpdate(DocumentEvent e) { filter(); }
        });
        navigate(0);
    }

    private JButton action(String text, Runnable task) {
        JButton button = new JButton(text);
        button.addActionListener(e -> {
            try { task.run(); }
            catch (IllegalArgumentException ex) { error(ex); }
        });
        return button;
    }

    private void error(Exception e) {
        Audit.failure("Операция отклонена", e);
        showMessageDialog(this, e.getMessage(), "Ошибка", ERROR_MESSAGE);
    }

    /** Меняет раздел и сбрасывает поиск.
     * @param index номер раздела от 0 до 6
     */
    void navigate(int index) {
        tab = index;
        ui.select(tab);
        search.setText("");
        ui.tools.removeAll();
        if (tab < RecordsTable.TYPES.size()) {
            var add = action("Добавить", () -> edit(null));
            add.setBackground(Workspace.BLUE);
            add.setForeground(Color.WHITE);
            ui.tools.add(add);
            ui.tools.add(action("Изменить", () -> edit(table.selected(db))));
            ui.tools.add(action("Удалить", this::delete));
            ui.tools.add(Box.createHorizontalStrut(12));
            ui.tools.add(search);
            table.showRows(db, tab);
            scroll.setViewportView(table);
            scroll.setColumnHeaderView(table.getTableHeader());
            filter();
        } else {
            if (tab == 4) {
                ui.tools.add(new JLabel("Издание"));
                selection.setModel(new DefaultComboBoxModel<>(db.all(Publication.class)
                        .toArray(Publication[]::new)));
                selection.setPreferredSize(new Dimension(290, 34));
                ui.tools.add(selection);
            }
            ui.tools.add(format);
            ui.tools.add(export);
            scroll.setColumnHeaderView(null);
            scroll.setViewportView(page);
            report();
        }
        ui.tools.revalidate();
        ui.tools.repaint();
    }

    private void status(String note) {
        status.setText(filename + (dirty ? "   •   Есть изменения" : "") + "      " + note);
    }

    private void filter() {
        table.filter(search.getText());
        status("Строк показано " + table.getRowCount() + " из " + table.getModel().getRowCount());
    }

    private void report() {
        Reports reports = db.reports();
        current = switch (tab) {
            case 4 -> selection.getSelectedItem() instanceof Publication p ? reports.subscribers(p) : null;
            case 5 -> reports.stock();
            default -> reports.delivery();
        };
        export.setEnabled(current != null);
        page.setText(current == null ? "<html>Сначала добавьте издание.</html>" : Exporter.html(current));
        page.setCaretPosition(0);
        status(current == null ? "Нет изданий" : "Всего экземпляров — " + current.total());
        Audit.info("Просмотр отчёта, раздел " + tab);
    }

    private void edit(Entry old) {
        Card form = new Card(db, RecordsTable.TYPES.get(tab), old);
        while (showConfirmDialog(this, form, old == null ? "Новая запись" : "Запись №" + old.id(),
                OK_CANCEL_OPTION, PLAIN_MESSAGE) == OK_OPTION) {
            try {
                db.put(form.value());
                dirty = true;
                navigate(tab);
                return;
            } catch (IllegalArgumentException e) { error(e); }
        }
    }

    private void delete() {
        Entry row = table.selected(db);
        if (showConfirmDialog(this, "Удалить запись №" + row.id() + "?", "Удаление",
                YES_NO_OPTION) == YES_OPTION) {
            db.remove(row.id());
            dirty = true;
            navigate(tab);
        }
    }

    private boolean discard() {
        return !dirty || showConfirmDialog(this, "Продолжить без сохранения изменений?",
                "Есть изменения", YES_NO_OPTION) == YES_OPTION;
    }

    private Path choose(boolean write, String ext) {
        JFileChooser dialog = new JFileChooser(".");
        dialog.setFileFilter(new FileNameExtensionFilter("*." + ext, ext));
        int choice = write ? dialog.showSaveDialog(this) : dialog.showOpenDialog(this);
        if (choice != JFileChooser.APPROVE_OPTION) return null;
        Path file = dialog.getSelectedFile().toPath();
        if (write && !file.toString().toLowerCase(java.util.Locale.ROOT).endsWith("." + ext))
            file = Path.of(file + "." + ext);
        if (write && Files.exists(file) && showConfirmDialog(this, "Заменить " + file + "?",
                "Запись файла", YES_NO_OPTION) != YES_OPTION) return null;
        return file;
    }

    private void load(boolean empty) {
        if (!discard()) return;
        try {
            Path file = empty ? null : choose(false, "xml");
            if (!empty && file == null) return;
            var next = empty ? new Registry() : XmlStore.read(file);
            db.close();
            db = next;
            filename = empty ? "Без имени" : file.getFileName().toString();
            dirty = false;
            navigate(0);
        } catch (IOException e) { error(e); }
    }

    private void save(boolean exporting) {
        var writer = (Exporter.Format) format.getSelectedItem();
        Path file = choose(true, exporting ? writer.extension() : "xml");
        if (file == null) return;
        try {
            if (exporting) writer.save(current, file);
            else {
                XmlStore.write(file, db);
                dirty = false;
                filename = file.getFileName().toString();
            }
            status("Сохранено в " + file);
        } catch (IOException e) { error(e); }
    }

    /** Открывает указанное отделение или демонстрационный пример.
     * @param args необязательный путь к файлу XML */
    public static void main(String[] args) {
        Audit.start();
        SwingUtilities.invokeLater(() -> {
            Workspace.theme();
            Path file = Path.of(args.length == 0 ? "example.xml" : args[0]);
            Registry initial = null;
            if (args.length > 0 || Files.exists(file)) {
                try { initial = XmlStore.read(file); }
                catch (IOException ex) {
                    Audit.failure("Ошибка открытия", ex);
                    showMessageDialog(null, ex.getMessage(), "Ошибка открытия", ERROR_MESSAGE);
                }
            }
            var panel = initial == null ? new PostWorker(new Registry(), "Без имени")
                    : new PostWorker(initial, file.getFileName().toString());
            JFrame frame = new JFrame("Работник почты");
            frame.setContentPane(panel);
            frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            frame.addWindowListener(new WindowAdapter() {
                public void windowClosing(WindowEvent e) {
                    if (panel.discard()) {
                        panel.db.close();
                        frame.dispose();
                        Audit.info("Завершение приложения");
                    }
                }
            });
            frame.setMinimumSize(new Dimension(970, 550));
            frame.setSize(1190, 730);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
