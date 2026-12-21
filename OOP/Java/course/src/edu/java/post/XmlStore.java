package edu.java.post;

import edu.java.post.Registry.*;
import java.io.*;
import java.nio.file.*;
import javax.xml.parsers.*;
import javax.xml.stream.*;
import org.w3c.dom.*;
import org.xml.sax.SAXException;

/** Чтение и безопасная замена файла отделения в кодировке UTF-8. */
public final class XmlStore {
    private XmlStore() {}

    private static int number(Element e, String key) {
        return Integer.parseInt(e.getAttribute(key));
    }

    /**
     * Собирает отдельный реестр. Порядок справочников и подписок в XML произволен.
     * @param file путь к XML отделения
     * @return полностью проверенный реестр
     * @throws IOException если файл недоступен или данные некорректны
     */
    public static Registry read(Path file) throws IOException {
        var factory = DocumentBuilderFactory.newInstance();
        try (var in = Files.newInputStream(file)) {
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            Element root = factory.newDocumentBuilder().parse(in).getDocumentElement();
            if (!root.getTagName().equals("post") || !root.getAttribute("version").equals("1"))
                throw new IOException("Ожидается файл отделения <post version=\"1\">.");
            Registry result = new Registry();
            try {
                populate(root, result);
                Audit.info("Загрузка XML завершена");
                return result;
            } catch (IOException | RuntimeException e) {
                result.close();
                throw e;
            }
        } catch (ParserConfigurationException | SAXException | IllegalArgumentException e) {
            throw new IOException("Ошибка XML. " + e.getMessage(), e);
        }
    }

    private static void populate(Element root, Registry result) throws IOException {
        var ids = new java.util.HashSet<Integer>();
        NodeList nodes = root.getChildNodes();
        for (boolean links : new boolean[]{false, true}) {
            for (int i = 0; i < nodes.getLength(); i++) {
                if (!(nodes.item(i) instanceof Element e)) continue;
                if (e.getTagName().equals("subscription") != links) continue;
                int id = number(e, "id");
                String name = e.getAttribute("name");
                Entry row = switch (e.getTagName()) {
                    case "client" -> new Client(id, name, e.getAttribute("address"));
                    case "carrier" -> new Carrier(id, name, e.getAttribute("district"));
                    case "publication" -> new Publication(id, name, Kind.valueOf(e.getAttribute("kind")));
                    case "subscription" -> new Subscription(id, number(e, "client"),
                            number(e, "publication"), number(e, "carrier"), number(e, "copies"));
                    default -> throw new IOException("Неизвестный элемент " + e.getTagName());
                };
                if (!ids.add(id))
                    throw new IOException("Повтор номера " + id);
                result.put(row);
            }
        }
    }

    private static void element(XMLStreamWriter w, String tag, int id, Object... fields)
            throws XMLStreamException {
        w.writeCharacters("\n  ");
        w.writeEmptyElement(tag);
        w.writeAttribute("id", Integer.toString(id));
        for (int i = 0; i < fields.length; i += 2)
            w.writeAttribute(fields[i].toString(), fields[i + 1].toString());
    }

    /**
     * Сначала формирует временный XML в каталоге назначения, затем заменяет файл.
     * @param file путь назначения
     * @param data данные для записи
     * @throws IOException при ошибке создания либо замены файла
     */
    public static void write(Path file, Registry data) throws IOException {
        Path tmp = Files.createTempFile(file.toAbsolutePath().getParent(), "post-", ".tmp");
        try {
            try (var out = Files.newOutputStream(tmp)) {
                var w = XMLOutputFactory.newFactory().createXMLStreamWriter(out, "UTF-8");
                w.writeStartDocument("UTF-8", "1.0");
                w.writeStartElement("post");
                w.writeAttribute("version", "1");
                for (Client c : data.all(Client.class))
                    element(w, "client", c.id(), "name", c.name(), "address", c.address());
                for (Carrier p : data.all(Carrier.class))
                    element(w, "carrier", p.id(), "name", p.name(), "district", p.district());
                for (Publication p : data.all(Publication.class))
                    element(w, "publication", p.id(), "name", p.title(), "kind", p.kind());
                for (Subscription s : data.all(Subscription.class))
                    element(w, "subscription", s.id(), "client", s.client(), "publication",
                            s.publication(), "carrier", s.carrier(), "copies", s.copies());
                w.writeCharacters("\n");
                w.writeEndElement();
                w.writeEndDocument();
                w.close();
            }
            try {
                Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            Audit.info("Сохранение XML завершено");
        } catch (XMLStreamException e) {
            throw new IOException("Ошибка записи XML", e);
        } finally {
            Files.deleteIfExists(tmp);
        }
    }
}
