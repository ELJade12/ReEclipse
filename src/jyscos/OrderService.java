package jyscos;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * This class has the rules for placing, changing and deleting orders while keeping the product
 * stock correct. Placing an order takes stock out, and changing or deleting an
 * order puts it back. It does no printing or window work, so the GUI
 * can use it and it can be tested on its own.
 *
 * Student number: 21327332
 */
public class OrderService {

    private OrderManager orders;
    private ProductManager products;

    /**
     * This creates the service.
     *
     * @param orders   where the orders are stored
     * @param products where the products (and their stock) are stored
     */
    public OrderService(OrderManager orders, ProductManager products) {
        this.orders = orders;
        this.products = products;
    }

    /** @return today's date as dd/mm/yyyy */
    public static String todayAsText() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    /**
     * This places a new order. It checks there is enough stock for every line, stores
     * the order and then takes the stock out. Nothing changes if a check fails.
     *
     * @param order the order to place (it must already hold its product lines)
     * @throws IllegalArgumentException if the order has no lines, a product is
     *         missing, there is not enough stock or the order id is already used
     */
    public void placeOrder(Order order) {
        ArrayList<OrderItem> items = order.getItems();
        checkItems(items, null);
        orders.addOrder(order);
        for (OrderItem item : items) {
            products.reduceStock(item.getProductId(), item.getQuantity());
        }
    }

    /**
     * This changes an existing order. The old lines are put back into stock, then the
     * new lines are taken out. Nothing changes if a check fails.
     *
     * @param order        the order to change
     * @param customerId   the (possibly new) customer's id
     * @param customerName the (possibly new) customer's name
     * @param newItems     the lines the order should have from now on
     * @throws IllegalArgumentException if the new lines are not allowed
     */
    public void updateOrder(Order order, int customerId, String customerName,
            ArrayList<OrderItem> newItems) {
        checkItems(newItems, order);
        order.setCustomer(customerId, customerName);
        for (OrderItem old : order.getItems()) {
            products.restoreStock(old.getProductId(), old.getQuantity());
            order.removeItem(old.getProductId());
        }
        for (OrderItem item : newItems) {
            products.reduceStock(item.getProductId(), item.getQuantity());
            order.addItem(item);
        }
    }

    /**
     * This deletes an order and puts all of its stock back.
     *
     * @param id the id of the order to delete
     * @return true if the order was deleted, false if there was no such order
     */
    public boolean deleteOrder(int id) {
        Order order = orders.findById(id);
        if (order == null) {
            return false;
        }
        for (OrderItem item : order.getItems()) {
            products.restoreStock(item.getProductId(), item.getQuantity());
        }
        return orders.deleteOrder(id);
    }

    /**
     * This checks that the lines can be supplied. When an existing order is being
     * changed, the stock it already holds counts as available again.
     */
    private void checkItems(ArrayList<OrderItem> items, Order existing) {
        if (items.isEmpty()) {
            throw new IllegalArgumentException("An order needs at least one product.");
        }
        for (OrderItem item : items) {
            int needed = 0;
            for (OrderItem other : items) {
                if (other.getProductId() == item.getProductId()) {
                    needed += other.getQuantity();
                }
            }
            int oldQuantity = 0;
            if (existing != null) {
                OrderItem old = existing.findItem(item.getProductId());
                if (old != null) {
                    oldQuantity = old.getQuantity();
                }
            }
            Product product = products.findById(item.getProductId());
            if (product == null) {
                // If a product was deleted after the order was made, it can stay on the order but the amount can't go up.
                if (needed > oldQuantity) {
                    throw new IllegalArgumentException("Product " + item.getProductName()
                            + " (ID " + item.getProductId() + ") no longer exists.");
                }
            } else if (needed > product.getQuantity() + oldQuantity) {
                throw new IllegalArgumentException("Only " + (product.getQuantity() + oldQuantity)
                        + " of " + product.getName() + " available.");
            }
        }
    }
}
