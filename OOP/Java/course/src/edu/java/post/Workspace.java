package edu.java.post;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.*;
import java.util.function.IntConsumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Оформление главной формы и навигация между таблицами и отчётами. */
final class Workspace {
    /** Цвет меню. */
    static final Color NAVY = new Color(23, 52, 83);
    /** Цвет основной команды. */
    static final Color BLUE = new Color(28, 99, 186);
    private static final String[] NAMES = {"Подписки", "Клиенты", "Почтальоны", "Издания",
            "Подписчики издания", "Поступление", "Отчёт о доставке"};
    private final JToggleButton[] items = new JToggleButton[NAMES.length];
    /** Боковое меню. */
    final JPanel menu = new JPanel();
    /** Заголовок раздела. */
    final JLabel heading = new JLabel();
    /** Команды текущего раздела. */
    final JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));

    /** Устанавливает стиль до создания компонентов. */
    static void theme() {
        FlatLightLaf.setup();
        UIManager.put("defaultFont", new Font("SansSerif", Font.PLAIN, 14));
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Button.margin", new Insets(7, 12, 7, 12));
        UIManager.put("Table.alternateRowColor", new Color(244, 248, 252));
        UIManager.put("TableHeader.background", new Color(227, 236, 247));
        UIManager.put("TableHeader.foreground", NAVY);
        UIManager.put("Table.selectionInactiveBackground", new Color(211, 230, 252));
        UIManager.put("Component.focusColor", BLUE);
    }

    /** Формирует боковое меню.
     * @param navigate обработчик выбора раздела
     */
    Workspace(IntConsumer navigate) {
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(NAVY);
        menu.setBorder(new EmptyBorder(20, 12, 20, 12));
        label("Работник почты", 19, Color.WHITE);
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < NAMES.length; i++) {
            if (i == 0 || i == 4) {
                menu.add(Box.createVerticalStrut(24));
                label(i == 0 ? "УЧЁТ" : "ОТЧЁТЫ", 12, new Color(161, 197, 232));
            }
            int tab = i;
            var button = new JToggleButton(NAMES[i]);
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setMaximumSize(new Dimension(206, 41));
            button.setPreferredSize(new Dimension(206, 41));
            button.setMargin(new Insets(9, 12, 9, 12));
            button.putClientProperty("FlatLaf.style", "background: #173453; foreground: #ffffff;"
                    + "selectedBackground: #2867a7; selectedForeground: #ffffff; hoverBackground: #24537f;"
                    + "borderWidth: 0; focusWidth: 0; arc: 10");
            button.addActionListener(e -> navigate.accept(tab));
            items[i] = button;
            group.add(button);
            menu.add(button);
        }
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 24f));
        heading.setForeground(NAVY);
    }

    private void label(String text, int size, Color color) {
        var label = new JLabel(text);
        label.setBorder(new EmptyBorder(4, 12, 8, 0));
        label.setFont(label.getFont().deriveFont(Font.BOLD, size));
        label.setForeground(color);
        menu.add(label);
    }

    /** Синхронизирует выделение и заголовок.
     * @param tab номер раздела
     */
    void select(int tab) {
        items[tab].setSelected(true);
        heading.setText(NAMES[tab]);
    }
}
