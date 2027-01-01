package jyscos;

import java.util.ArrayList;

/**
 * This is one order. It is made by one customer, on one date, for one or more products.
 * The customer's name is copied into the order so it still reads correctly if
 * the customer is edited or deleted later.
 *
 * Student number: 21327332
 */
public class Order {

    private int id;
    private int customerId;
    private String customerName;
    private String date;
    private ArrayList<OrderItem> items = new ArrayList<OrderItem>();

    /**
     * This creates an empty order. Products are added with {@link #addItem(OrderItem)}.
     *
     * @param id           unique id for the order
     * @param customerId   the id of the customer who made the order
     * @param customerName the customer's name (must not be empty)
     * @param date         the order date as dd/mm/yyyy
     * @throws IllegalArgumentException if the name is empty or the date is not valid
     */
    public Order(int id, int customerId, String customerName, String date) {
        this.id = id;
        setCustomer(customerId, customerName);
        if (!InputHelper.isValidDate(date)) {
            throw new IllegalArgumentException("Order date must be a valid date as dd/mm/yyyy.");
        }
        this.date = date;
    }

    /** @return the order's unique id */
    public int getId() {
        return id;
    }

    /** @return the id of the customer who made the order */
    public int getCustomerId() {
        return customerId;
    }

    /** @return the name of the customer who made the order */
    public String getCustomerName() {
        return customerName;
    }

    /** @return the order date as dd/mm/yyyy */
    public String getDate() {
        return date;
    }

    /**
     * This changes which customer the order belongs to.
     *
     * @param customerId   the new customer's id
     * @param customerName the new customer's name (must not be empty)
     * @throws IllegalArgumentException if the name is empty
     */
    public void setCustomer(int customerId, String customerName) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        this.customerId = customerId;
        this.customerName = customerName.trim();
    }

    /**
     * This adds a product line. If the order already has a line for the same product,
     * the quantity is added to that line instead of making a second one.
     *
     * @param item the line to add
     */
    public void addItem(OrderItem item) {
        OrderItem existing = findItem(item.getProductId());
        if (existing == null) {
            items.add(item);
        } else {
            existing.setQuantity(existing.getQuantity() + item.getQuantity());
        }
    }

    /**
     * This finds the line for a product.
     *
     * @param productId the product's id
     * @return the matching line, or null if the order has none for that product
     */
    public OrderItem findItem(int productId) {
        for (OrderItem item : items) {
            if (item.getProductId() == productId) {
                return item;
            }
        }
        return null;
    }

    /**
     * This removes the line for a product.
     *
     * @param productId the product's id
     * @return the removed line, or null if the order had none for that product
     */
    public OrderItem removeItem(int productId) {
        OrderItem item = findItem(productId);
        if (item != null) {
            items.remove(item);
        }
        return item;
    }

    /** @return a copy of the list of product lines */
    public ArrayList<OrderItem> getItems() {
        return new ArrayList<OrderItem>(items);
    }

    /** @return the total cost of the whole order in pounds */
    public double getTotal() {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getTotal();
        }
        return total;
    }

    /** @return a one-line summary of the order that is easy to read */
    @Override
    public String toString() {
        return String.format("Order %d | %s | Customer: %s (ID %d) | %d product(s) | Total: GBP %.2f",
                id, date, customerName, customerId, items.size(), getTotal());
    }

    /** @return a description over several lines that includes every product line */
    public String getDetails() {
        String text = "Order " + id + " | Date: " + date + "\n"
                + "Customer: " + customerName + " (ID " + customerId + ")\n";
        for (OrderItem item : items) {
            text += "   " + item + "\n";
        }
        text += String.format("Total: GBP %.2f", getTotal());
        return text;
    }
}
