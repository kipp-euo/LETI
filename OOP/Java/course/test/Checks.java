package edu.java.post;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import edu.java.post.Registry.*;

/** Создаёт иллюстрации руководства и образцы экспорта из действующих компонентов. */
public final class Checks {
    private static void layout(Container c) {
        c.doLayout();
        for (Component child : c.getComponents())
            if (child instanceof Container panel) layout(panel);
    }

    private static void capture(JComponent panel, String file, int width, int height) {
        panel.setSize(width, height);
        layout(panel);
        layout(panel);
        var img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        var g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        panel.printAll(g);
        g.dispose();
        try { ImageIO.write(img, "png", new File("images/" + file + ".png")); }
        catch (IOException e) { throw new UncheckedIOException(e); }
    }

    public static void main(String[] args) throws Exception {
        Files.createDirectories(Path.of("images"));
        Audit.start();
        try (Registry db = XmlStore.read(Path.of("example.xml"))) {
            SwingUtilities.invokeAndWait(() -> {
                Workspace.theme();
                var ui = new PostWorker(db, "example.xml");
                for (int i = 0; i < 7; i++) {
                    ui.navigate(i);
                    capture(ui, "view" + i, 1160, i == 6 ? 965 : 562);
                }
                ui.navigate(0);
                ui.search.setText("иванов");
                ui.table.setRowSelectionInterval(1, 1);
                capture(ui, "search", 1160, 562);
                var form = new Card(db, Subscription.class, db.get(19, Subscription.class));
                form.setBorder(BorderFactory.createTitledBorder("Запись №19"));
                capture(form, "card", 485, 330);
            });
            for (var format : Exporter.Format.values())
                format.save(db.reports().delivery(), Path.of("delivery." + format.extension()));
        }
    }
}
