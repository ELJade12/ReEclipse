package jyscos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for OrderManager: storing, finding and deleting orders, and
 * handing out ids.
 *
 * Student number: 21327332
 */
public class OrderManagerTest {

    private OrderManager manager;
    private Order first;
    private Order second;

    /** Each test starts with a fresh manager holding two orders. */
    @Before
    public void setUp() {
        manager = new OrderManager();
        first = new Order(1, 1, "Ann Lee", "30/12/2026");
        second = new Order(2, 2, "Bob Ray", "31/12/2026");
        manager.addOrder(first);
        manager.addOrder(second);
    }

    @Test
    public void newManagerIsEmptyAndStartsAtIdOne() {
        OrderManager empty = new OrderManager();
        assertTrue(empty.isEmpty());
        assertEquals(1, empty.getNextId());
    }

    @Test
    public void addedOrdersCanBeFoundById() {
        assertSame(first, manager.findById(1));
        assertSame(second, manager.findById(2));
        assertFalse(manager.isEmpty());
    }

    @Test
    public void findingAnUnknownIdGivesNull() {
        assertNull(manager.findById(99));
    }

    @Test(expected = IllegalArgumentException.class)
    public void addingTheSameIdTwiceIsRejected() {
        manager.addOrder(new Order(1, 3, "Cat Day", "01/01/2027"));
    }

    @Test
    public void nextIdStaysAheadOfEveryIdUsed() {
        assertEquals(3, manager.getNextId());
        manager.addOrder(new Order(10, 1, "Ann Lee", "01/01/2027"));
        assertEquals(11, manager.getNextId());
        manager.addOrder(new Order(5, 1, "Ann Lee", "01/01/2027"));
        assertEquals(11, manager.getNextId());
    }

    @Test
    public void deletingAnOrderRemovesIt() {
        assertTrue(manager.deleteOrder(1));
        assertNull(manager.findById(1));
        assertEquals(1, manager.getAllOrders().size());
    }

    @Test
    public void deletingAnUnknownIdReturnsFalse() {
        assertFalse(manager.deleteOrder(99));
        assertEquals(2, manager.getAllOrders().size());
    }

    @Test
    public void changingTheReturnedListDoesNotChangeTheManager() {
        manager.getAllOrders().clear();
        assertEquals(2, manager.getAllOrders().size());
        assertSame(first, manager.findById(1));
    }
}
