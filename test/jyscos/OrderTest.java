package jyscos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for Order: its customer, its date and its list of product lines.
 *
 * Student number: 21327332
 */
public class OrderTest {

    private Order order;

    /** Each test starts with an empty order for Ann Lee. */
    @Before
    public void setUp() {
        order = new Order(1, 7, "Ann Lee", "30/12/2026");
    }

    @Test
    public void orderStoresItsValues() {
        assertEquals(1, order.getId());
        assertEquals(7, order.getCustomerId());
        assertEquals("Ann Lee", order.getCustomerName());
        assertEquals("30/12/2026", order.getDate());
        assertTrue(order.getItems().isEmpty());
        assertEquals(0, order.getTotal(), 0.0001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void impossibleDateIsRejected() {
        new Order(1, 7, "Ann Lee", "31/02/2026");
    }

    @Test(expected = IllegalArgumentException.class)
    public void wrongDateFormatIsRejected() {
        new Order(1, 7, "Ann Lee", "2026-12-30");
    }

    @Test(expected = IllegalArgumentException.class)
    public void blankCustomerNameIsRejected() {
        new Order(1, 7, "   ", "30/12/2026");
    }

    @Test
    public void customerCanBeChanged() {
        order.setCustomer(8, "  Bob Ray ");
        assertEquals(8, order.getCustomerId());
        assertEquals("Bob Ray", order.getCustomerName());
    }

    @Test
    public void rejectedCustomerChangeLeavesTheOldCustomerInPlace() {
        try {
            order.setCustomer(8, "");
        } catch (IllegalArgumentException expected) {
            // this is what should happen
        }
        assertEquals(7, order.getCustomerId());
        assertEquals("Ann Lee", order.getCustomerName());
    }

    @Test
    public void itemsCanBeAddedAndFound() {
        OrderItem cola = new OrderItem(3, "Cola", 0.99, 2);
        order.addItem(cola);
        assertSame(cola, order.findItem(3));
        assertNull(order.findItem(4));
        assertEquals(1, order.getItems().size());
    }

    @Test
    public void addingTheSameProductAgainMergesTheQuantities() {
        order.addItem(new OrderItem(3, "Cola", 0.99, 2));
        order.addItem(new OrderItem(3, "Cola", 0.99, 5));
        assertEquals(1, order.getItems().size());
        assertEquals(7, order.findItem(3).getQuantity());
    }

    @Test
    public void totalAddsUpEveryLine() {
        order.addItem(new OrderItem(1, "Bread", 1.20, 4));   // 4.80
        order.addItem(new OrderItem(3, "Cola", 0.99, 2));    // 1.98
        assertEquals(6.78, order.getTotal(), 0.0001);
    }

    @Test
    public void removingAnItemTakesItOffAndReturnsIt() {
        OrderItem cola = new OrderItem(3, "Cola", 0.99, 2);
        order.addItem(cola);
        assertSame(cola, order.removeItem(3));
        assertNull(order.findItem(3));
        assertTrue(order.getItems().isEmpty());
    }

    @Test
    public void removingAnItemThatIsNotThereReturnsNull() {
        assertNull(order.removeItem(99));
    }

    @Test
    public void changingTheReturnedListDoesNotChangeTheOrder() {
        order.addItem(new OrderItem(3, "Cola", 0.99, 2));
        ArrayList<OrderItem> copy = order.getItems();
        copy.clear();
        assertEquals(1, order.getItems().size());
    }

    @Test
    public void toStringGivesAOneLineSummary() {
        order.addItem(new OrderItem(1, "Bread", 1.20, 4));
        String text = order.toString();
        assertTrue(text.contains("Order 1"));
        assertTrue(text.contains("Ann Lee"));
        assertTrue(text.contains("1 product(s)"));
        assertTrue(text.contains("GBP 4.80"));
    }

    @Test
    public void detailsListEveryLineAndTheTotal() {
        order.addItem(new OrderItem(1, "Bread", 1.20, 4));
        order.addItem(new OrderItem(3, "Cola", 0.99, 2));
        String text = order.getDetails();
        assertTrue(text.contains("Date: 30/12/2026"));
        assertTrue(text.contains("Bread"));
        assertTrue(text.contains("Cola"));
        assertTrue(text.contains("Total: GBP 6.78"));
    }
}
