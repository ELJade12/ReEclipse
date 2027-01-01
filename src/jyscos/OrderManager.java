package jyscos;

import java.util.ArrayList;

/**
 * This class stores the list of orders. It does no printing or reading from the
 * console, so the GUI can reuse it and it can be tested on its own.
 *
 * Student number: 21327332
 */
public class OrderManager {

    private ArrayList<Order> orders = new ArrayList<Order>();
    private int nextId = 1;

    /**
     * This gives the id that the next new order should use.
     *
     * @return the next free id
     */
    public int getNextId() {
        return nextId;
    }

    /**
     * This adds an order. The next free id is always kept ahead of every id used,
     * which also keeps things correct when orders are loaded from a file.
     *
     * @param order the order to add
     * @throws IllegalArgumentException if an order with the same id already exists
     */
    public void addOrder(Order order) {
        if (findById(order.getId()) != null) {
            throw new IllegalArgumentException("An order with ID " + order.getId() + " already exists.");
        }
        orders.add(order);
        if (order.getId() >= nextId) {
            nextId = order.getId() + 1;
        }
    }

    /**
     * This finds an order by id.
     *
     * @param id the id to look for
     * @return the matching order, or null if there is none
     */
    public Order findById(int id) {
        for (Order o : orders) {
            if (o.getId() == id) {
                return o;
            }
        }
        return null;
    }

    /**
     * This deletes the order with the given id.
     *
     * @param id the id of the order to delete
     * @return true if an order was deleted, false if the id was not found
     */
    public boolean deleteOrder(int id) {
        Order order = findById(id);
        if (order == null) {
            return false;
        }
        orders.remove(order);
        return true;
    }

    /** @return a new list of all the orders (changing it does not change the manager) */
    public ArrayList<Order> getAllOrders() {
        return new ArrayList<Order>(orders);
    }

    /** @return true if there are no orders */
    public boolean isEmpty() {
        return orders.isEmpty();
    }
}
