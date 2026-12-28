package jyscos;

import java.util.Scanner;

/**
 * Entry point for the Jyscos Remote Stock Control System.
 * Handles the welcome message, the main menu and the menu loop.
 *
 * Student number: 21327332
 */
public class Main {

    /** Menu option numbers, named so the code reads clearly. */
    private static final int ADD_PRODUCT = 1;
    private static final int VIEW_PRODUCT = 2;
    private static final int EDIT_PRODUCT = 3;
    private static final int DELETE_PRODUCT = 4;
    private static final int LIST_TYPES = 5;
    private static final int CUSTOMERS = 6;
    private static final int EXIT = 7;

    /** Task 1: prints the welcome message. */
    private static void printWelcome() {
        System.out.println("=======================================");
        System.out.println("  Welcome to Jyscos Stock Control");
        System.out.println("=======================================");
    }

    /** Task 2 (and 6, 8): prints the structured menu. */
    private static void printMenu() {
        System.out.println();
        System.out.println("--- Main Menu ---");
        System.out.println(ADD_PRODUCT + ". Add a new product");
        System.out.println(VIEW_PRODUCT + ". View a specific product");
        System.out.println(EDIT_PRODUCT + ". Edit the details of a specific product");
        System.out.println(DELETE_PRODUCT + ". Delete a specific product");
        System.out.println(LIST_TYPES + ". List all product types");
        System.out.println(CUSTOMERS + ". Customer menu");
        System.out.println(EXIT + ". Exit the program");
    }

    /** Tasks 3, 5, 6 and 8: the menu loop, connected to the product and customer menus. */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ProductMenu productMenu = new ProductMenu(scanner, new ProductManager());
        CustomerMenu customerMenu = new CustomerMenu(scanner, new CustomerManager());
        printWelcome();

        boolean running = true;
        while (running) {
            printMenu();
            int choice = InputHelper.readInt(scanner, "Enter your choice: ");

            switch (choice) {
                case ADD_PRODUCT:
                    productMenu.addProduct();
                    break;
                case VIEW_PRODUCT:
                    productMenu.viewProduct();
                    break;
                case EDIT_PRODUCT:
                    productMenu.editProduct();
                    break;
                case DELETE_PRODUCT:
                    productMenu.deleteProduct();
                    break;
                case LIST_TYPES:
                    productMenu.listProductTypes();
                    break;
                case CUSTOMERS:
                    customerMenu.run();
                    break;
                case EXIT:
                    System.out.println("Goodbye, thanks for using Jyscos!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please choose 1-7.");
            }
        }
        scanner.close();
    }
}
