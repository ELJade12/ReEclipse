package jyscos;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * These are the console screens for orders: add, view all, view one, edit and delete.
 * It asks the user for input and passes the work on to the managers.
 * Stock goes down when a product is added to an order, and goes back up if the
 * product is removed from the order or the order is cancelled or deleted.
 *
 * Student number: 21327332
 */
public class OrderMenu {

    private static final int ADD = 1;
    private static final int VIEW_ALL = 2;
    private static final int VIEW_ONE = 3;
    private static final int EDIT = 4;
    private static final int DELETE = 5;
    private static final int BACK = 6;

    private Scanner scanner;
    private OrderManager orders;
    private ProductManager products;
    private CustomerManager customers;

    /**
     * This creates the order menu.
     *
     * @param scanner   the shared scanner for console input
     * @param orders    the order store
     * @param products  the product store (used to check and change stock)
     * @param customers the customer store (used to choose who the order is for)
     */
    public OrderMenu(Scanner scanner, OrderManager orders, ProductManager products,
            CustomerManager customers) {
        this.scanner = scanner;
        this.orders = orders;
        this.products = products;
        this.customers = customers;
    }

    /** Task 10: shows the order menu and keeps looping until the user goes back. */
    public void run() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("--- Order Menu ---");
            System.out.println(ADD + ". Add a new order");
            System.out.println(VIEW_ALL + ". View all orders");
            System.out.println(VIEW_ONE + ". View a single order");
            System.out.println(EDIT + ". Edit an order's details");
            System.out.println(DELETE + ". Delete an order");
            System.out.println(BACK + ". Back to the main menu");
            int choice = InputHelper.readInt(scanner, "Enter your choice: ");

            switch (choice) {
                case ADD:
                    addOrder();
                    break;
                case VIEW_ALL:
                    viewAllOrders();
                    break;
                case VIEW_ONE:
                    viewOrder();
                    break;
                case EDIT:
                    editOrder();
                    break;
                case DELETE:
                    deleteOrder();
                    break;
                case BACK:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please choose 1-6.");
            }
        }
    }

    /** @return today's date as dd/mm/yyyy */
    private static String todayAsText() {
        LocalDate now = LocalDate.now();
        return String.format("%02d/%02d/%d", now.getDayOfMonth(), now.getMonthValue(), now.getYear());
    }

    /**
     * This asks the user for an order id and gives back the matching order.
     * It prints a message and gives back null if there is no match.
     */
    private Order askForOrder() {
        if (orders.isEmpty()) {
            System.out.println("There are no orders yet.");
            return null;
        }
        int id = InputHelper.readInt(scanner, "Enter the order ID: ");
        Order order = orders.findById(id);
        if (order == null) {
            System.out.println("No order found with ID " + id + ".");
        }
        return order;
    }

    /**
     * This asks the user for a customer id and gives back the matching customer.
     * It prints a message and gives back null if there is no match.
     */
    private Customer askForCustomer() {
        int id = InputHelper.readInt(scanner, "Enter the customer ID: ");
        Customer customer = customers.findById(id);
        if (customer == null) {
            System.out.println("No customer found with ID " + id + ".");
        }
        return customer;
    }

    /**
     * This asks for a product and a quantity, takes that many out of stock and adds
     * them to the order.
     *
     * @param order the order to add to
     * @return true if a product was added
     */
    private boolean addProductToOrder(Order order) {
        int id = InputHelper.readInt(scanner, "Enter the product ID: ");
        Product product = products.findById(id);
        if (product == null) {
            System.out.println("No product found with ID " + id + ".");
            return false;
        }
        if (product.getQuantity() == 0) {
            System.out.println("Sorry, " + product.getName() + " is out of stock.");
            return false;
        }
        System.out.println(product);
        int quantity = InputHelper.readPositiveInt(scanner, "Quantity to order: ");
        if (quantity > product.getQuantity()) {
            System.out.println("Only " + product.getQuantity() + " in stock. Nothing was added.");
            return false;
        }
        products.reduceStock(id, quantity);
        order.addItem(new OrderItem(id, product.getName(), product.getPrice(), quantity));
        System.out.println("Added " + quantity + " x " + product.getName() + " to the order.");
        return true;
    }

    /**
     * This puts everything in an order back into stock. Products that have been
     * deleted since the order was made are skipped.
     *
     * @param order the order whose products should be put back
     */
    private void putStockBack(Order order) {
        for (OrderItem item : order.getItems()) {
            if (!products.restoreStock(item.getProductId(), item.getQuantity())) {
                System.out.println("Note: " + item.getProductName()
                        + " no longer exists, so its stock could not be put back.");
            }
        }
    }

    /** Task 10a: creates a new order for a customer. */
    private void addOrder() {
        System.out.println("--- Add a new order ---");
        if (customers.isEmpty()) {
            System.out.println("There are no customers yet. Add a customer first.");
            return;
        }
        if (products.isEmpty()) {
            System.out.println("There are no products yet. Add a product first.");
            return;
        }
        Customer customer = askForCustomer();
        if (customer == null) {
            return;
        }

        Order order = new Order(orders.getNextId(), customer.getId(), customer.getName(), todayAsText());
        boolean adding = true;
        while (adding) {
            addProductToOrder(order);
            adding = InputHelper.readYesNo(scanner, "Add another product to this order?");
        }

        if (order.getItems().isEmpty()) {
            System.out.println("No products were added, so no order was made.");
            return;
        }
        System.out.println();
        System.out.println(order.getDetails());
        if (InputHelper.readYesNo(scanner, "Place this order?")) {
            orders.addOrder(order);
            System.out.println("Order placed.");
        } else {
            putStockBack(order);
            System.out.println("Order cancelled. The stock has been put back.");
        }
    }

    /** Task 10b: shows a one-line summary of every order. */
    private void viewAllOrders() {
        System.out.println("--- All orders ---");
        if (orders.isEmpty()) {
            System.out.println("There are no orders yet.");
            return;
        }
        for (Order o : orders.getAllOrders()) {
            System.out.println(o);
        }
    }

    /** Task 10c: shows one order in full, chosen by id. */
    private void viewOrder() {
        System.out.println("--- View an order ---");
        Order order = askForOrder();
        if (order != null) {
            System.out.println(order.getDetails());
        }
    }

    /** Task 10d: lets the user change the customer or the products in an order. */
    private void editOrder() {
        System.out.println("--- Edit an order ---");
        Order order = askForOrder();
        if (order == null) {
            return;
        }

        boolean editing = true;
        while (editing) {
            System.out.println();
            System.out.println(order.getDetails());
            System.out.println("1. Change the customer");
            System.out.println("2. Add a product");
            System.out.println("3. Remove a product");
            System.out.println("4. Change the quantity of a product");
            System.out.println("5. Finish editing");
            int choice = InputHelper.readInt(scanner, "What would you like to change? ");

            switch (choice) {
                case 1:
                    Customer customer = askForCustomer();
                    if (customer != null) {
                        order.setCustomer(customer.getId(), customer.getName());
                        System.out.println("Customer changed.");
                    }
                    break;
                case 2:
                    if (products.isEmpty()) {
                        System.out.println("There are no products yet.");
                    } else {
                        addProductToOrder(order);
                    }
                    break;
                case 3:
                    removeProductFromOrder(order);
                    break;
                case 4:
                    changeQuantity(order);
                    break;
                case 5:
                    editing = false;
                    break;
                default:
                    System.out.println("Invalid option. Please choose 1-5.");
            }
        }
        System.out.println("Order updated:");
        System.out.println(order.getDetails());
    }

    /**
     * This removes one product from an order and puts its stock back.
     *
     * @param order the order being edited
     */
    private void removeProductFromOrder(Order order) {
        if (order.getItems().size() == 1) {
            System.out.println("An order needs at least one product. Delete the order instead.");
            return;
        }
        int id = InputHelper.readInt(scanner, "Enter the product ID to remove: ");
        OrderItem item = order.removeItem(id);
        if (item == null) {
            System.out.println("That product is not in this order.");
            return;
        }
        if (!products.restoreStock(item.getProductId(), item.getQuantity())) {
            System.out.println("Note: that product no longer exists, so its stock could not be put back.");
        }
        System.out.println("Removed " + item.getProductName() + " from the order.");
    }

    /**
     * This changes how many of one product are in an order, and adjusts the stock to match.
     *
     * @param order the order being edited
     */
    private void changeQuantity(Order order) {
        int id = InputHelper.readInt(scanner, "Enter the product ID to change: ");
        OrderItem item = order.findItem(id);
        if (item == null) {
            System.out.println("That product is not in this order.");
            return;
        }
        int newQuantity = InputHelper.readPositiveInt(scanner, "New quantity: ");
        int difference = newQuantity - item.getQuantity();

        if (difference > 0) {
            if (!products.reduceStock(id, difference)) {
                System.out.println("Not enough stock (or the product no longer exists). Nothing was changed.");
                return;
            }
        } else if (difference < 0) {
            products.restoreStock(id, -difference);
        }
        item.setQuantity(newQuantity);
        System.out.println("Quantity changed.");
    }

    /** Task 10e: deletes an order after asking the user to confirm, and puts its stock back. */
    private void deleteOrder() {
        System.out.println("--- Delete an order ---");
        Order order = askForOrder();
        if (order == null) {
            return;
        }
        System.out.println(order.getDetails());
        if (InputHelper.readYesNo(scanner, "Are you sure you want to delete this order?")) {
            putStockBack(order);
            orders.deleteOrder(order.getId());
            System.out.println("Order deleted. The stock has been put back.");
        } else {
            System.out.println("Delete cancelled.");
        }
    }
}
