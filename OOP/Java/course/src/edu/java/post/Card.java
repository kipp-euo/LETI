package edu.java.post;

import javax.swing.*;
import java.awt.*;
import edu.java.post.Registry.*;

/** Карточка записи. Списки содержат сами объекты, поэтому однофамильцы различимы. */
final class Card extends JPanel {
    private final Class<? extends Entry> type;
    private final int id;
    private final JTextField name = new JTextField(26);
    private final JTextField detail = new JTextField(26);
    private final JComboBox<Kind> kind = new JComboBox<>(Kind.values());
    private final JComboBox<Client> client = new JComboBox<>();
    private final JComboBox<Carrier> carrier = new JComboBox<>();
    private final JComboBox<Publication> publication = new JComboBox<>();
    private final JTextField copies = new JTextField("1");

    /** Создаёт форму по типу записи.
     * @param db текущий реестр
     * @param type тип карточки
     * @param old запись для правки или null для добавления
     */
    Card(Registry db, Class<? extends Entry> type, Entry old) {
        super(new GridLayout(0, 1, 0, 4));
        this.type = type;
        id = old == null ? db.nextId() : old.id();
        if (type == Subscription.class) {
            db.all(Client.class).forEach(client::addItem);
            db.all(Publication.class).forEach(publication::addItem);
            db.all(Carrier.class).forEach(carrier::addItem);
            if (client.getItemCount() == 0 || publication.getItemCount() == 0 || carrier.getItemCount() == 0)
                throw new IllegalArgumentException("Сначала заполните все три справочника.");
            field("Клиент", client);
            field("Издание", publication);
            field("Почтальон", carrier);
            field("Экземпляров на выпуск", copies);
        } else if (type == Publication.class) {
            field("Название", name);
            field("Вид издания", kind);
        } else {
            field("ФИО", name);
            field(type == Client.class ? "Адрес доставки" : "Участок", detail);
        }
        if (old instanceof Client c) {
            name.setText(c.name());
            detail.setText(c.address());
        } else if (old instanceof Carrier p) {
            name.setText(p.name());
            detail.setText(p.district());
        } else if (old instanceof Publication p) {
            name.setText(p.title());
            kind.setSelectedItem(p.kind());
        } else if (old instanceof Subscription s) {
            client.setSelectedItem(db.get(s.client(), Client.class));
            publication.setSelectedItem(db.get(s.publication(), Publication.class));
            carrier.setSelectedItem(db.get(s.carrier(), Carrier.class));
            copies.setText(Integer.toString(s.copies()));
        }
    }

    private void field(String title, JComponent input) {
        add(new JLabel(title));
        add(input);
    }

    /** Читает данные формы.
     * @return новая версия записи
     * @throws IllegalArgumentException при ошибке ввода
     */
    Entry value() {
        if (type == Client.class) return new Client(id, name.getText(), detail.getText());
        if (type == Carrier.class) return new Carrier(id, name.getText(), detail.getText());
        if (type == Publication.class) return new Publication(id, name.getText(), (Kind) kind.getSelectedItem());
        try {
            return new Subscription(id, ((Client) client.getSelectedItem()).id(),
                    ((Publication) publication.getSelectedItem()).id(),
                    ((Carrier) carrier.getSelectedItem()).id(), Integer.parseInt(copies.getText().strip()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Введите целое число экземпляров от 1 до 2147483647.");
        }
    }
}
