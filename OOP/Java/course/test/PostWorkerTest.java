package edu.java.post;

import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import org.junit.*;
import static org.junit.Assert.*;
import edu.java.post.Registry.*;

public class PostWorkerTest extends Fixture {
    @BeforeClass public static void theme() throws Exception {
        SwingUtilities.invokeAndWait(Workspace::theme);
    }

    private void check(Consumer<PostWorker> action) throws Exception {
        SwingUtilities.invokeAndWait(() -> action.accept(new PostWorker(db, "example.xml")));
    }
    @Test public void allViews() throws Exception {
        check(ui -> {
            for (int i=0; i<7; i++) {
                ui.navigate(i);
                if (i<4) assertEquals(new int[]{7,5,3,5}[i], ui.table.getRowCount());
            }
        });
    }
    @Test public void sortedSelection() throws Exception {
        check(ui -> {
            ui.table.getRowSorter().toggleSortOrder(0);
            ui.table.getRowSorter().toggleSortOrder(0);
            ui.table.setRowSelectionInterval(0,0);
            assertEquals(20, ui.table.selected(db).id());
        });
    }
    @Test public void literalSearch() throws Exception {
        check(ui -> {
            ui.search.setText("иванов");
            assertEquals(2,ui.table.getRowCount());
            ui.search.setText("[");
            assertEquals(0,ui.table.getRowCount());
            ui.search.setText("");
            assertEquals(7,ui.table.getRowCount());
        });
    }
    @Test public void noSelection() throws Exception {
        check(ui -> assertThrows(DataException.class, () -> ui.table.selected(db)));
    }
    @Test public void cardsPreserveFields() throws Exception {
        check(ui -> {
            for (var type : RecordsTable.TYPES)
                for (Entry entry : db.all(type)) assertEquals(entry, new Card(db,type,entry).value());
        });
    }
    @Test public void emptyCatalogs() throws Exception {
        check(ui -> {
            try (var blank = new Registry()) {
                assertThrows(IllegalArgumentException.class, () -> new Card(blank,Subscription.class,null));
            }
        });
    }
}
