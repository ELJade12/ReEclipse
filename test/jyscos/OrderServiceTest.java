package jyscos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for OrderService: that placing, changing and deleting orders keeps
 * the product stock correct, and that a refused change leaves everything as it was.
 *
 * Student number: 21327332
 */
public class OrderServiceTest {

    private ProductManager products;
    private OrderManager orders;
    private OrderService service;

    /** Each test starts with Bread (10 in stock), Cola (20 in stock) and no orders. */
    @Before
    public void setUp() {
        products = new ProductManager();
        products.addProduct(new FreshProduct(1, "Bread", 1.20, 10, "01/02/2027"));
        products.addProduct(new DrinkProduct(3, "Cola", 0.99, 20, 330));
        orders = new OrderManager();
        service = new OrderService(orders, products);
    }

    /** Builds an order for Ann Lee with the given lines, given as product id and quantity pairs. */
    private Order makeOrder(int id, int... productAndQuantity) {
        Order order = new Order(id, 1, "Ann Lee", "30/12/2026");
        for (int i = 0; i < productAndQuantity.length; i += 2) {
            Product p = products.findById(productAndQuantity[i]);
            order.addItem(new OrderItem(p.getId(), p.getName(), p.getPrice(), productAndQuantity[i + 1]));
        }
        return order;
    }

    private int stock(int productId) {
        return products.findById(productId).getQuantity();
    }

    private ArrayList<OrderItem> lines(int... productAndQuantity) {
        return makeOrder(99, productAndQuantity).getItems();
    }

    // ---------- placing an order ----------

    @Test
    public void placingAnOrderStoresItAndTakesTheStockOut() {
        Order order = makeOrder(1, 1, 4, 3, 2);
        service.placeOrder(order);
        assertEquals(order, orders.findById(1));
        assertEquals(6, stock(1));
        assertEquals(18, stock(3));
    }

    @Test
    public void anOrderCanTakeAllTheStockThatIsLeft() {
        service.placeOrder(makeOrder(1, 1, 10));
        assertEquals(0, stock(1));
    }

    @Test
    public void placingAnOrderForMoreThanIsInStockIsRejectedAndChangesNothing() {
        try {
            service.placeOrder(makeOrder(1, 1, 11));
            assertTrue("should have been rejected", false);
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("Only 10"));
        }
        assertEquals(10, stock(1));
        assertTrue(orders.isEmpty());
    }

    @Test
    public void ifOneLineIsTooBigNoStockIsTakenForAnyLine() {
        try {
            service.placeOrder(makeOrder(1, 3, 5, 1, 11));
            assertTrue("should have been rejected", false);
        } catch (IllegalArgumentException expected) {
            // this is what should happen
        }
        assertEquals(20, stock(3));
        assertEquals(10, stock(1));
        assertTrue(orders.isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void anOrderWithNoLinesIsRejected() {
        service.placeOrder(makeOrder(1));
    }

    @Test
    public void anOrderForAProductThatDoesNotExistIsRejected() {
        Order order = new Order(1, 1, "Ann Lee", "30/12/2026");
        order.addItem(new OrderItem(42, "Ghost", 1.00, 1));
        try {
            service.placeOrder(order);
            assertTrue("should have been rejected", false);
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("no longer exists"));
        }
        assertTrue(orders.isEmpty());
    }

    @Test
    public void anOrderIdThatIsAlreadyUsedIsRejectedAndNoStockIsTaken() {
        service.placeOrder(makeOrder(1, 1, 2));
        try {
            service.placeOrder(makeOrder(1, 1, 3));
            assertTrue("should have been rejected", false);
        } catch (IllegalArgumentException expected) {
            // this is what should happen
        }
        assertEquals(8, stock(1));
        assertEquals(1, orders.getAllOrders().size());
    }

    // ---------- changing an order ----------

    @Test
    public void loweringAQuantityPutsTheDifferenceBackInStock() {
        Order order = makeOrder(1, 1, 4);
        service.placeOrder(order);
        service.updateOrder(order, 1, "Ann Lee", lines(1, 1));
        assertEquals(9, stock(1));
        assertEquals(1, order.findItem(1).getQuantity());
    }

    @Test
    public void raisingAQuantityTakesTheDifferenceOutOfStock() {
        Order order = makeOrder(1, 1, 4);
        service.placeOrder(order);
        service.updateOrder(order, 1, "Ann Lee", lines(1, 7));
        assertEquals(3, stock(1));
    }

    @Test
    public void anOrderCanUseTheStockItAlreadyHolds() {
        Order order = makeOrder(1, 1, 4);
        service.placeOrder(order);                    // stock is now 6
        service.updateOrder(order, 1, "Ann Lee", lines(1, 10));   // 6 left + 4 already held = 10
        assertEquals(0, stock(1));
    }

    @Test
    public void swappingTheProductsPutsOneBackAndTakesTheOtherOut() {
        Order order = makeOrder(1, 1, 4);
        service.placeOrder(order);
        service.updateOrder(order, 1, "Ann Lee", lines(3, 5));
        assertEquals(10, stock(1));
        assertEquals(15, stock(3));
        assertNull(order.findItem(1));
        assertEquals(5, order.findItem(3).getQuantity());
    }

    @Test
    public void changingTheCustomerIsStored() {
        Order order = makeOrder(1, 1, 4);
        service.placeOrder(order);
        service.updateOrder(order, 2, "Bob Ray", lines(1, 4));
        assertEquals(2, order.getCustomerId());
        assertEquals("Bob Ray", order.getCustomerName());
        assertEquals(6, stock(1));
    }

    @Test
    public void aChangeBeyondTheStockIsRejectedAndNothingChanges() {
        Order order = makeOrder(1, 1, 4);
        service.placeOrder(order);                    // stock is now 6
        try {
            service.updateOrder(order, 2, "Bob Ray", lines(1, 11));
            assertTrue("should have been rejected", false);
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("Only 10"));
        }
        assertEquals(6, stock(1));
        assertEquals(4, order.findItem(1).getQuantity());
        assertEquals("Ann Lee", order.getCustomerName());
    }

    @Test
    public void aChangeToNoLinesIsRejectedAndNothingChanges() {
        Order order = makeOrder(1, 1, 4);
        service.placeOrder(order);
        try {
            service.updateOrder(order, 1, "Ann Lee", new ArrayList<OrderItem>());
            assertTrue("should have been rejected", false);
        } catch (IllegalArgumentException expected) {
            // this is what should happen
        }
        assertEquals(6, stock(1));
        assertEquals(1, order.getItems().size());
    }

    @Test
    public void aBlankCustomerNameIsRejectedBeforeAnyStockMoves() {
        Order order = makeOrder(1, 1, 4);
        service.placeOrder(order);
        try {
            service.updateOrder(order, 2, "  ", lines(1, 8));
            assertTrue("should have been rejected", false);
        } catch (IllegalArgumentException expected) {
            // this is what should happen
        }
        assertEquals(6, stock(1));
        assertEquals(4, order.findItem(1).getQuantity());
        assertEquals(1, order.getCustomerId());
    }

    // ---------- deleting an order ----------

    @Test
    public void deletingAnOrderPutsAllItsStockBack() {
        service.placeOrder(makeOrder(1, 1, 4, 3, 2));
        assertTrue(service.deleteOrder(1));
        assertEquals(10, stock(1));
        assertEquals(20, stock(3));
        assertTrue(orders.isEmpty());
    }

    @Test
    public void deletingAnOrderThatDoesNotExistReturnsFalseAndChangesNothing() {
        service.placeOrder(makeOrder(1, 1, 4));
        assertFalse(service.deleteOrder(99));
        assertEquals(6, stock(1));
        assertEquals(1, orders.getAllOrders().size());
    }

    // ---------- a product deleted after the order was made ----------

    @Test
    public void anOrderCanStillBeDeletedAfterItsProductWasDeleted() {
        service.placeOrder(makeOrder(1, 1, 4, 3, 2));
        products.deleteProduct(1);
        assertTrue(service.deleteOrder(1));
        assertEquals(20, stock(3));
        assertTrue(orders.isEmpty());
    }

    @Test
    public void aLineForADeletedProductCanStayTheSameOrShrinkButNotGrow() {
        Order order = makeOrder(1, 1, 4);
        service.placeOrder(order);
        products.deleteProduct(1);

        service.updateOrder(order, 1, "Ann Lee", keepDeleted(4, 3, 1));
        assertEquals(4, order.findItem(1).getQuantity());

        service.updateOrder(order, 1, "Ann Lee", keepDeleted(2, 3, 1));
        assertEquals(2, order.findItem(1).getQuantity());

        try {
            service.updateOrder(order, 1, "Ann Lee", keepDeleted(3, 3, 1));
            assertTrue("should have been rejected", false);
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("no longer exists"));
        }
        assertEquals(2, order.findItem(1).getQuantity());
    }

    /** Lines for the deleted Bread (id 1) plus some Cola, built without looking Bread up. */
    private ArrayList<OrderItem> keepDeleted(int breadQuantity, int colaId, int colaQuantity) {
        ArrayList<OrderItem> list = new ArrayList<OrderItem>();
        list.add(new OrderItem(1, "Bread", 1.20, breadQuantity));
        Product cola = products.findById(colaId);
        list.add(new OrderItem(cola.getId(), cola.getName(), cola.getPrice(), colaQuantity));
        return list;
    }

    // ---------- today's date ----------

    @Test
    public void todayAsTextIsAValidDate() {
        assertTrue(InputHelper.isValidDate(OrderService.todayAsText()));
    }
}
