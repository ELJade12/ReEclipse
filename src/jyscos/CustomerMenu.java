package jyscos;

import java.util.Scanner;

/**
 * These are the console screens for customers: add, view all, view one, edit and delete.
 * It asks the user for input and passes the work on to the CustomerManager.
 *
 * Student number: 21327332
 */
public class CustomerMenu {

    private static final int ADD = 1;
    private static final int VIEW_ALL = 2;
    private static final int VIEW_ONE = 3;
    private static final int EDIT = 4;
    private static final int DELETE = 5;
    private static final int BACK = 6;

    private Scanner scanner;
    private CustomerManager manager;

    /**
     * This creates the customer menu.
     *
     * @param scanner the shared scanner for console input
     * @param manager the customer store
     */
    public CustomerMenu(Scanner scanner, CustomerManager manager) {
        this.scanner = scanner;
        this.manager = manager;
    }

    /** Task 8: shows the customer menu and keeps looping until the user goes back. */
    public void run() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("--- Customer Menu ---");
            System.out.println(ADD + ". Add a new customer");
            System.out.println(VIEW_ALL + ". View all customers");
            System.out.println(VIEW_ONE + ". View a single customer");
            System.out.println(EDIT + ". Edit a customer's details");
            System.out.println(DELETE + ". Delete a customer");
            System.out.println(BACK + ". Back to the main menu");
            int choice = InputHelper.readInt(scanner, "Enter your choice: ");

            switch (choice) {
                case ADD:
                    addCustomer();
                    break;
                case VIEW_ALL:
                    viewAllCustomers();
                    break;
                case VIEW_ONE:
                    viewCustomer();
                    break;
                case EDIT:
                    editCustomer();
                    break;
                case DELETE:
                    deleteCustomer();
                    break;
                case BACK:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please choose 1-6.");
            }
        }
    }

    /**
     * This asks the user for an id and gives back the matching customer.
     * It prints a message and gives back null if there is no match.
     */
    private Customer askForCustomer() {
        if (manager.isEmpty()) {
            System.out.println("There are no customers yet.");
            return null;
        }
        int id = InputHelper.readInt(scanner, "Enter the customer ID: ");
        Customer customer = manager.findById(id);
        if (customer == null) {
            System.out.println("No customer found with ID " + id + ".");
        }
        return customer;
    }

    /** Task 8a: adds a new customer. */
    private void addCustomer() {
        System.out.println("--- Add a new customer ---");
        String name = InputHelper.readNonEmptyString(scanner, "Name: ");
        String email = InputHelper.readEmail(scanner, "Email: ");
        String phone = InputHelper.readPhone(scanner, "Phone number: ");

        Customer customer = new Customer(manager.getNextId(), name, email, phone);
        manager.addCustomer(customer);
        System.out.println("Customer added:");
        System.out.println(customer);
    }

    /** Task 8b: shows every customer. */
    private void viewAllCustomers() {
        System.out.println("--- All customers ---");
        if (manager.isEmpty()) {
            System.out.println("There are no customers yet.");
            return;
        }
        for (Customer c : manager.getAllCustomers()) {
            System.out.println(c);
        }
    }

    /** Task 8c: shows one customer, chosen by id. */
    private void viewCustomer() {
        System.out.println("--- View a customer ---");
        Customer customer = askForCustomer();
        if (customer != null) {
            System.out.println(customer);
        }
    }

    /** Task 8d: lets the user change a customer's details. */
    private void editCustomer() {
        System.out.println("--- Edit a customer ---");
        Customer customer = askForCustomer();
        if (customer == null) {
            return;
        }

        boolean editing = true;
        while (editing) {
            System.out.println();
            System.out.println("Current details: " + customer);
            System.out.println("1. Change name");
            System.out.println("2. Change email");
            System.out.println("3. Change phone number");
            System.out.println("4. Finish editing");
            int choice = InputHelper.readInt(scanner, "What would you like to change? ");

            switch (choice) {
                case 1:
                    customer.setName(InputHelper.readNonEmptyString(scanner, "New name: "));
                    break;
                case 2:
                    customer.setEmail(InputHelper.readEmail(scanner, "New email: "));
                    break;
                case 3:
                    customer.setPhone(InputHelper.readPhone(scanner, "New phone number: "));
                    break;
                case 4:
                    editing = false;
                    break;
                default:
                    System.out.println("Invalid option. Please choose 1-4.");
            }
        }
        System.out.println("Customer updated:");
        System.out.println(customer);
    }

    /** Task 8e: deletes a customer after asking the user to confirm. */
    private void deleteCustomer() {
        System.out.println("--- Delete a customer ---");
        Customer customer = askForCustomer();
        if (customer == null) {
            return;
        }
        System.out.println(customer);
        if (InputHelper.readYesNo(scanner, "Are you sure you want to delete this customer?")) {
            manager.deleteCustomer(customer.getId());
            System.out.println("Customer deleted.");
        } else {
            System.out.println("Delete cancelled.");
        }
    }
}
