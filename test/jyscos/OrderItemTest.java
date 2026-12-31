package jyscos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Unit tests for OrderItem: one line of an order (a product, a price and a quantity).
 *
 * Student number: 21327332
 */
public class OrderItemTest {

    @Test
    public void itemStoresItsValues() {
        OrderItem item = new OrderItem(3, "Cola", 0.99, 4);
        assertEquals(3, item.getProductId());
        assertEquals("Cola", item.getProductName());
        assertEquals(0.99, item.getUnitPrice(), 0.0001);
        assertEquals(4, item.getQuantity());
    }

    @Test
    public void productNameIsTrimmed() {
        assertEquals("Cola", new OrderItem(3, "  Cola ", 0.99, 4).getProductName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void blankProductNameIsRejected() {
        new OrderItem(3, "  ", 0.99, 4);
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativePriceIsRejected() {
        new OrderItem(3, "Cola", -0.01, 4);
    }

    @Test(expected = IllegalArgumentException.class)
    public void notANumberPriceIsRejected() {
        new OrderItem(3, "Cola", Double.NaN, 4);
    }

    @Test
    public void zeroPriceIsAllowed() {
        assertEquals(0, new OrderItem(3, "Sample", 0, 2).getTotal(), 0.0001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void zeroQuantityIsRejected() {
        new OrderItem(3, "Cola", 0.99, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativeQuantityIsRejected() {
        new OrderItem(3, "Cola", 0.99, -1);
    }

    @Test
    public void quantityCanBeChangedToAValidValue() {
        OrderItem item = new OrderItem(3, "Cola", 0.99, 4);
        item.setQuantity(10);
        assertEquals(10, item.getQuantity());
    }

    @Test
    public void rejectedQuantityLeavesTheOldValueInPlace() {
        OrderItem item = new OrderItem(3, "Cola", 0.99, 4);
        try {
            item.setQuantity(0);
        } catch (IllegalArgumentException expected) {
            // this is what should happen
        }
        assertEquals(4, item.getQuantity());
    }

    @Test
    public void totalIsPriceTimesQuantity() {
        assertEquals(3.96, new OrderItem(3, "Cola", 0.99, 4).getTotal(), 0.0001);
    }

    @Test
    public void toStringShowsTheLineDetails() {
        String text = new OrderItem(3, "Cola", 0.99, 4).toString();
        assertTrue(text.contains("Cola"));
        assertTrue(text.contains("4 x GBP 0.99"));
        assertTrue(text.contains("GBP 3.96"));
    }
}
