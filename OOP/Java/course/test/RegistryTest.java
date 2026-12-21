package edu.java.post;

import org.junit.Test;
import static org.junit.Assert.*;
import edu.java.post.Registry.*;

public class RegistryTest extends Fixture {
    @Test public void initialTables() {
        assertEquals(5, db.all(Client.class).size());
        assertEquals(3, db.all(Carrier.class).size());
        assertEquals(5, db.all(Publication.class).size());
        assertEquals(7, db.all(Subscription.class).size());
        assertEquals(21, db.nextId());
    }

    @Test public void createChangeAndDelete() {
        db.put(new Client(21, " А ", " Дом "));
        db.put(new Carrier(22, "Б", "4"));
        db.put(new Publication(23, "В", Kind.Газета));
        db.put(new Subscription(24, 21, 23, 22, 3));
        assertEquals("Дом", db.get(21, Client.class).address());
        db.put(new Client(21, "Анна", "Новый адрес"));
        db.put(new Carrier(22, "Борис", "5"));
        db.put(new Publication(23, "Вести", Kind.Журнал));
        db.put(new Subscription(24, 21, 23, 22, 4));
        assertArrayEquals(new Object[]{24,"Анна","Новый адрес","Вести","Борис",4},
                db.subscriptionRows().get(7));
        for (int id : new int[]{24,21,22,23}) db.remove(id);
        assertEquals(21, db.nextId());
    }

    @Test public void linkedClient() { assertThrows(DataException.class, () -> db.remove(1)); }
    @Test public void linkedCarrier() { assertThrows(DataException.class, () -> db.remove(6)); }
    @Test public void linkedEdition() { assertThrows(DataException.class, () -> db.remove(10)); }
    @Test public void wrongReferenceType() {
        assertThrows(DataException.class, () -> db.put(new Subscription(21,1,6,7,1)));
    }
    @Test public void missingReference() {
        assertThrows(DataException.class, () -> db.put(new Subscription(21,1,100,7,1)));
    }
    @Test public void duplicatePairWithDifferentCarrier() {
        assertThrows(DataException.class, () -> db.put(new Subscription(21,1,10,7,1)));
        assertEquals(7, db.all(Subscription.class).size());
    }
    @Test public void failedEditPreservesOriginal() {
        var old = db.get(19, Subscription.class);
        assertThrows(DataException.class, () -> db.put(new Subscription(19,1,9,6,1)));
        assertEquals(old, db.get(19, Subscription.class));
    }
    @Test public void blankField() { assertThrows(DataException.class, () -> new Client(21," ","А")); }
    @Test public void nonPositiveQuantity() {
        for (int n : new int[]{0,-1})
            assertThrows(DataException.class, () -> new Subscription(21,1,11,6,n));
    }
    @Test public void numberCollision() {
        assertThrows(DataException.class, () -> db.put(new Carrier(1,"Б","2")));
    }
    @Test public void unknownNumber() { assertThrows(DataException.class, () -> db.remove(73)); }
    @Test public void databaseForeignKey() {
        try (var sql = new Database()) {
            assertThrows(DataException.class,
                    () -> sql.update("INSERT INTO subscriptions VALUES (1,2,3,4,5)"));
        }
    }
    @Test public void databaseConstraints() {
        try (var sql = new Database()) {
            sql.update("INSERT INTO clients VALUES(1,'И','А')");
            sql.update("INSERT INTO carriers VALUES(2,'П','Б')");
            sql.update("INSERT INTO publications VALUES(3,'В','Журнал')");
            String insert = "INSERT INTO subscriptions VALUES(?,1,3,2,?)";
            assertThrows(DataException.class, () -> sql.update(insert,4,0));
            sql.update(insert,4,1);
            assertThrows(DataException.class, () -> sql.update(insert,5,1));
            assertThrows(DataException.class, () -> sql.update("DELETE FROM clients WHERE id=1"));
        }
    }
}
