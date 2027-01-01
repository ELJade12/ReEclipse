package jyscos;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * These are the console screens for products: add, view, edit, delete and list types.
 * It asks the user for input and passes the work on to the ProductManager.
 *
 * Student number: 21327332
 */
public class ProductMenu {

    private Scanner scanner;
    private ProductManager manager;

    /**
     * This creates the product menu.
     *
     * @param scanner the shared scanner for console input
     * @param manager the product store
     */
    public ProductMenu(Scanner scanner, ProductManager manager) {
        this.scanner = scanner;
        this.manager = manager;
    }

    /**
     * This asks the user for an id and gives back the matching product.
     * It prints a message and gives back null if there is no match.
     */
    private Product askForProduct() {
        if (manager.isEmpty()) {
            System.out.println("There are no products yet.");
            return null;
        }
        int id = InputHelper.readInt(scanner, "Enter the product ID: ");
        Product product = manager.findById(id);
        if (product == null) {
            System.out.println("No product found with ID " + id + ".");
        }
        return product;
    }

    /** Task 5a and 6: adds a new product of the type the user chooses. */
    public void addProduct() {
        System.out.println("--- Add a new product ---");
        System.out.println("1. " + Product.FRESH + " (has an expiry date)");
        System.out.println("2. " + Product.FROZEN + " (has a storage temperature)");
        System.out.println("3. " + Product.DRINK + " (has a volume)");

        int type = 0;
        while (type < 1 || type > 3) {
            type = InputHelper.readInt(scanner, "Choose the product type (1-3): ");
            if (type < 1 || type > 3) {
                System.out.println("Please choose 1, 2 or 3.");
            }
        }

        String name = InputHelper.readNonEmptyString(scanner, "Name: ");
        double price = InputHelper.readNonNegativeDouble(scanner, "Price (GBP): ");
        int quantity = InputHelper.readNonNegativeInt(scanner, "Quantity in stock: ");
        int id = manager.getNextId();

        Product product;
        if (type == 1) {
            String expiry = InputHelper.readDate(scanner, "Expiry date (dd/mm/yyyy): ");
            product = new FreshProduct(id, name, price, quantity, expiry);
        } else if (type == 2) {
            double temp = readFrozenTemperature("Storage temperature in C (-50 to 0): ");
            product = new FrozenProduct(id, name, price, quantity, temp);
        } else {
            int volume = InputHelper.readPositiveInt(scanner, "Volume in ml: ");
            product = new DrinkProduct(id, name, price, quantity, volume);
        }

        manager.addProduct(product);
        System.out.println("Product added:");
        System.out.println(product);
    }

    /**
     * This reads a storage temperature between -50 and 0.
     *
     * @param prompt the text shown to the user
     * @return the temperature entered
     */
    private double readFrozenTemperature(String prompt) {
        while (true) {
            double temp = InputHelper.readDouble(scanner, prompt);
            if (temp <= 0 && temp >= -50) {
                return temp;
            }
            System.out.println("Frozen food must be stored between -50 and 0 degrees C.");
        }
    }

    /** Task 5b: shows one product, chosen by id. */
    public void viewProduct() {
        System.out.println("--- View a product ---");
        Product product = askForProduct();
        if (product != null) {
            System.out.println(product);
        }
    }

    /** Task 5c: lets the user change the details of a product. */
    public void editProduct() {
        System.out.println("--- Edit a product ---");
        Product product = askForProduct();
        if (product == null) {
            return;
        }

        boolean editing = true;
        while (editing) {
            System.out.println();
            System.out.println("Current details: " + product);
            System.out.println("1. Change name");
            System.out.println("2. Change price");
            System.out.println("3. Change quantity");
            System.out.println("4. Change " + extraDetailName(product));
            System.out.println("5. Finish editing");
            int choice = InputHelper.readInt(scanner, "What would you like to change? ");

            switch (choice) {
                case 1:
                    product.setName(InputHelper.readNonEmptyString(scanner, "New name: "));
                    break;
                case 2:
                    product.setPrice(InputHelper.readNonNegativeDouble(scanner, "New price (GBP): "));
                    break;
                case 3:
                    product.setQuantity(InputHelper.readNonNegativeInt(scanner, "New quantity: "));
                    break;
                case 4:
                    editExtraDetail(product);
                    break;
                case 5:
                    editing = false;
                    break;
                default:
                    System.out.println("Invalid option. Please choose 1-5.");
            }
        }
        System.out.println("Product updated:");
        System.out.println(product);
    }

    /**
     * This gives the name of the detail that only this kind of product has.
     *
     * @param product the product being edited
     * @return e.g. "expiry date"
     */
    private String extraDetailName(Product product) {
        if (product instanceof FreshProduct) {
            return "expiry date";
        } else if (product instanceof FrozenProduct) {
            return "storage temperature";
        } else {
            return "volume";
        }
    }

    /**
     * This changes the detail that only this kind of product has.
     *
     * @param product the product being edited
     */
    private void editExtraDetail(Product product) {
        if (product instanceof FreshProduct) {
            FreshProduct fresh = (FreshProduct) product;
            fresh.setExpiryDate(InputHelper.readDate(scanner, "New expiry date (dd/mm/yyyy): "));
        } else if (product instanceof FrozenProduct) {
            FrozenProduct frozen = (FrozenProduct) product;
            frozen.setStorageTemperature(readFrozenTemperature("New storage temperature in C (-50 to 0): "));
        } else {
            DrinkProduct drink = (DrinkProduct) product;
            drink.setVolumeMl(InputHelper.readPositiveInt(scanner, "New volume in ml: "));
        }
    }

    /** Task 5d: deletes a product after asking the user to confirm. */
    public void deleteProduct() {
        System.out.println("--- Delete a product ---");
        Product product = askForProduct();
        if (product == null) {
            return;
        }
        System.out.println(product);
        if (InputHelper.readYesNo(scanner, "Are you sure you want to delete this product?")) {
            manager.deleteProduct(product.getId());
            System.out.println("Product deleted.");
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    /** Task 6: lists every product type, how many products each one has, and those products. */
    public void listProductTypes() {
        System.out.println("--- Product types ---");
        String[] types = {Product.FRESH, Product.FROZEN, Product.DRINK};
        for (String type : types) {
            ArrayList<Product> matches = manager.getProductsByType(type);
            System.out.println();
            System.out.println(type + " (" + matches.size() + " products)");
            if (matches.isEmpty()) {
                System.out.println("   No products of this type yet.");
            }
            for (Product p : matches) {
                System.out.println("   " + p);
            }
        }
    }
}
