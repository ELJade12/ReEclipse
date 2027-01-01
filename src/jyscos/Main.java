package jyscos;

import java.io.IOException;
import java.util.Scanner;

/**
 * This is the Entry point for the Jyscos Remote Stock Control System.
 * It handles the welcome message, the main menu and the menu loop.
 *
 * Student number: 21327332
 */
public class Main {

    /** These are the menu option numbers. They have names so the code is easy to read. */
    private static final int ADD_PRODUCT = 1;
    private static final int VIEW_PRODUCT = 2;
    private static final int EDIT_PRODUCT = 3;
    private static final int DELETE_PRODUCT = 4;
    private static final int LIST_TYPES = 5;
    private static final int CUSTOMERS = 6;
    private static final int ORDERS = 7;
    private static final int SAVE = 8;
    private static final int EXIT = 9;

    /** This is the folder where the data files are kept. */
    private static final String DATA_FOLDER = "data";

    /** Task 1: prints the welcome message. */
    private static void printWelcome() {
        System.out.println("=======================================");
        System.out.println("  Welcome to Jyscos Stock Control");
        System.out.println("=======================================");
    }

    /** Task 2 (and 6, 8, 10): prints the menu. */
    private static void printMenu() {
        System.out.println();
        System.out.println("--- Main Menu ---");
        System.out.println(ADD_PRODUCT + ". Add a new product");
        System.out.println(VIEW_PRODUCT + ". View a specific product");
        System.out.println(EDIT_PRODUCT + ". Edit the details of a specific product");
        System.out.println(DELETE_PRODUCT + ". Delete a specific product");
        System.out.println(LIST_TYPES + ". List all product types");
        System.out.println(CUSTOMERS + ". Customer menu");
        System.out.println(ORDERS + ". Order menu");
        System.out.println(SAVE + ". Save all data to files");
        System.out.println(EXIT + ". Save and exit the program");
    }

    /** Tasks 11 and 12: reads all the saved records back in when the program starts. */
    private static void loadData(FileManager fileManager, ProductManager products,
            CustomerManager customers, OrderManager orders) {
        try {
            int skipped = fileManager.loadAll(products, customers, orders);
            System.out.println("Saved data loaded from the '" + fileManager.getFolder() + "' folder.");
            if (skipped > 0) {
                System.out.println("Warning: " + skipped + " line(s) in the files could not be read and were skipped.");
            }
        } catch (IOException e) {
            System.out.println("Could not read the saved data: " + e.getMessage());
        }
    }

    /**
     * Task 11: writes all the records to the files.
     *
     * @return true if the save worked
     */
    private static boolean saveData(FileManager fileManager, ProductManager products,
            CustomerManager customers, OrderManager orders) {
        try {
            fileManager.saveAll(products, customers, orders);
            System.out.println("All data saved to the '" + fileManager.getFolder() + "' folder.");
            return true;
        } catch (IOException e) {
            System.out.println("Could not save the data: " + e.getMessage());
            return false;
        }
    }

    /** Tasks 3, 5, 6, 8, 10, 11 and 12: this is the menu loop. It connects the menus to the data files. */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ProductManager productManager = new ProductManager();
        CustomerManager customerManager = new CustomerManager();
        OrderManager orderManager = new OrderManager();
        FileManager fileManager = new FileManager(DATA_FOLDER);

        ProductMenu productMenu = new ProductMenu(scanner, productManager);
        CustomerMenu customerMenu = new CustomerMenu(scanner, customerManager);
        OrderMenu orderMenu = new OrderMenu(scanner, orderManager, productManager, customerManager);
        printWelcome();
        loadData(fileManager, productManager, customerManager, orderManager);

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
                case ORDERS:
                    orderMenu.run();
                    break;
                case SAVE:
                    saveData(fileManager, productManager, customerManager, orderManager);
                    break;
                case EXIT:
                    boolean saved = saveData(fileManager, productManager, customerManager, orderManager);
                    if (saved || InputHelper.readYesNo(scanner, "The data could not be saved. Exit anyway? (y/n): ")) {
                        System.out.println("Goodbye, thanks for using Jyscos!");
                        running = false;
                    }
                    break;
                default:
                    System.out.println("Invalid option. Please choose 1-9.");
            }
        }
        scanner.close();
    }
}
