package jyscos;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * This class saves all the records to text files and reads them back in again.
 * There is one file for each kind of record, and they are all kept in one folder:
 * products.txt, customers.txt, orders.txt and orderitems.txt.
 * Each line is one record, and its fields are split up by the "|" character.
 * It does no printing or reading from the console, so the GUI can reuse it
 * and it can be tested on its own.
 *
 * Student number: 21327332
 */
public class FileManager {

    private static final String SEPARATOR = "|";
    private static final String SPLIT_PATTERN = "\\|";

    private static final String PRODUCT_FILE = "products.txt";
    private static final String CUSTOMER_FILE = "customers.txt";
    private static final String ORDER_FILE = "orders.txt";
    private static final String ORDER_ITEM_FILE = "orderitems.txt";

    private String folder;

    /**
     * This creates a file manager.
     *
     * @param folder the folder the data files are kept in (it is made if it does not exist)
     * @throws IllegalArgumentException if the folder name is empty
     */
    public FileManager(String folder) {
        if (folder == null || folder.trim().isEmpty()) {
            throw new IllegalArgumentException("Folder name cannot be empty.");
        }
        this.folder = folder.trim();
    }

    /** @return the folder the data files are kept in */
    public String getFolder() {
        return folder;
    }

    // ---------------------------------------------------------------- saving

    /**
     * This writes every product, customer and order to its file.
     *
     * @param products  the products to save
     * @param customers the customers to save
     * @param orders    the orders to save
     * @throws IOException if a file cannot be written
     */
    public void saveAll(ProductManager products, CustomerManager customers, OrderManager orders)
            throws IOException {
        File dir = new File(folder);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Could not create the folder " + folder);
        }
        saveProducts(products);
        saveCustomers(customers);
        saveOrders(orders);
    }

    /**
     * This writes every product to the products file, one line each.
     *
     * @param products the products to save
     * @throws IOException if the file cannot be written
     */
    private void saveProducts(ProductManager products) throws IOException {
        PrintWriter out = new PrintWriter(new FileWriter(new File(folder, PRODUCT_FILE)));
        try {
            for (Product p : products.getAllProducts()) {
                out.println(p.getType() + SEPARATOR + p.getId() + SEPARATOR + clean(p.getName())
                        + SEPARATOR + p.getPrice() + SEPARATOR + p.getQuantity()
                        + SEPARATOR + p.getExtraDetail());
            }
        } finally {
            out.close();
        }
    }

    /**
     * This writes every customer to the customers file, one line each.
     *
     * @param customers the customers to save
     * @throws IOException if the file cannot be written
     */
    private void saveCustomers(CustomerManager customers) throws IOException {
        PrintWriter out = new PrintWriter(new FileWriter(new File(folder, CUSTOMER_FILE)));
        try {
            for (Customer c : customers.getAllCustomers()) {
                out.println(c.getId() + SEPARATOR + clean(c.getName()) + SEPARATOR + clean(c.getEmail())
                        + SEPARATOR + clean(c.getPhone()));
            }
        } finally {
            out.close();
        }
    }

    /**
     * This writes every order to the orders file and every order line to the order items file.
     *
     * @param orders the orders to save
     * @throws IOException if a file cannot be written
     */
    private void saveOrders(OrderManager orders) throws IOException {
        PrintWriter orderOut = new PrintWriter(new FileWriter(new File(folder, ORDER_FILE)));
        PrintWriter itemOut = new PrintWriter(new FileWriter(new File(folder, ORDER_ITEM_FILE)));
        try {
            for (Order o : orders.getAllOrders()) {
                orderOut.println(o.getId() + SEPARATOR + o.getCustomerId() + SEPARATOR
                        + clean(o.getCustomerName()) + SEPARATOR + o.getDate());
                for (OrderItem item : o.getItems()) {
                    itemOut.println(o.getId() + SEPARATOR + item.getProductId() + SEPARATOR
                            + clean(item.getProductName()) + SEPARATOR + item.getUnitPrice()
                            + SEPARATOR + item.getQuantity());
                }
            }
        } finally {
            orderOut.close();
            itemOut.close();
        }
    }

    /**
     * This stops text from breaking the layout of the file. The separator character is
     * swapped for a "/" so it cannot be mistaken for the end of a field.
     */
    private String clean(String text) {
        return text.replace(SEPARATOR, "/");
    }

    // --------------------------------------------------------------- loading

    /**
     * This reads every record back from the files into the managers.
     * A file that does not exist yet is treated as empty (this is the first run of the
     * program). A line that cannot be understood is skipped and counted.
     *
     * @param products  where the loaded products are put
     * @param customers where the loaded customers are put
     * @param orders    where the loaded orders are put
     * @return the number of lines that were skipped because they were not valid
     * @throws IOException if a file exists but cannot be read
     */
    public int loadAll(ProductManager products, CustomerManager customers, OrderManager orders)
            throws IOException {
        int skipped = 0;
        skipped += loadProducts(products);
        skipped += loadCustomers(customers);
        skipped += loadOrders(orders);
        skipped += loadOrderItems(orders);
        return skipped;
    }

    /**
     * This reads the products file into the manager and skips any damaged lines.
     *
     * @param products the manager to fill
     * @return how many lines were skipped
     * @throws IOException if the file exists but cannot be read
     */
    private int loadProducts(ProductManager products) throws IOException {
        int skipped = 0;
        File file = new File(folder, PRODUCT_FILE);
        if (!file.exists()) {
            return 0;
        }
        BufferedReader in = new BufferedReader(new FileReader(file));
        try {
            String line = in.readLine();
            while (line != null) {
                if (!line.trim().isEmpty()) {
                    try {
                        products.addProduct(parseProduct(line));
                    } catch (IllegalArgumentException e) {
                        skipped++;
                    }
                }
                line = in.readLine();
            }
        } finally {
            in.close();
        }
        return skipped;
    }

    /**
     * This turns one line of products.txt into a product.
     *
     * @throws IllegalArgumentException if the line is not a valid product
     *         (NumberFormatException is a kind of IllegalArgumentException)
     */
    private Product parseProduct(String line) {
        String[] parts = line.split(SPLIT_PATTERN, -1);
        if (parts.length != 6) {
            throw new IllegalArgumentException("Wrong number of fields.");
        }
        String type = parts[0];
        int id = Integer.parseInt(parts[1]);
        String name = parts[2];
        double price = Double.parseDouble(parts[3]);
        int quantity = Integer.parseInt(parts[4]);
        String extra = parts[5];

        if (type.equals(Product.FRESH)) {
            return new FreshProduct(id, name, price, quantity, extra);
        } else if (type.equals(Product.FROZEN)) {
            return new FrozenProduct(id, name, price, quantity, Double.parseDouble(extra));
        } else if (type.equals(Product.DRINK)) {
            return new DrinkProduct(id, name, price, quantity, Integer.parseInt(extra));
        }
        throw new IllegalArgumentException("Unknown product type: " + type);
    }

    /**
     * This reads the customers file into the manager and skips any damaged lines.
     *
     * @param customers the manager to fill
     * @return how many lines were skipped
     * @throws IOException if the file exists but cannot be read
     */
    private int loadCustomers(CustomerManager customers) throws IOException {
        int skipped = 0;
        File file = new File(folder, CUSTOMER_FILE);
        if (!file.exists()) {
            return 0;
        }
        BufferedReader in = new BufferedReader(new FileReader(file));
        try {
            String line = in.readLine();
            while (line != null) {
                if (!line.trim().isEmpty()) {
                    try {
                        String[] parts = line.split(SPLIT_PATTERN, -1);
                        if (parts.length != 4) {
                            throw new IllegalArgumentException("Wrong number of fields.");
                        }
                        customers.addCustomer(new Customer(Integer.parseInt(parts[0]),
                                parts[1], parts[2], parts[3]));
                    } catch (IllegalArgumentException e) {
                        skipped++;
                    }
                }
                line = in.readLine();
            }
        } finally {
            in.close();
        }
        return skipped;
    }

    /**
     * This reads the orders file and then the order items file into the manager, and skips any damaged lines.
     *
     * @param orders the manager to fill
     * @return how many lines were skipped
     * @throws IOException if a file exists but cannot be read
     */
    private int loadOrders(OrderManager orders) throws IOException {
        int skipped = 0;
        File file = new File(folder, ORDER_FILE);
        if (!file.exists()) {
            return 0;
        }
        BufferedReader in = new BufferedReader(new FileReader(file));
        try {
            String line = in.readLine();
            while (line != null) {
                if (!line.trim().isEmpty()) {
                    try {
                        String[] parts = line.split(SPLIT_PATTERN, -1);
                        if (parts.length != 4) {
                            throw new IllegalArgumentException("Wrong number of fields.");
                        }
                        orders.addOrder(new Order(Integer.parseInt(parts[0]),
                                Integer.parseInt(parts[1]), parts[2], parts[3]));
                    } catch (IllegalArgumentException e) {
                        skipped++;
                    }
                }
                line = in.readLine();
            }
        } finally {
            in.close();
        }
        return skipped;
    }

    /** This reads orderitems.txt and attaches each line to the order it belongs to. */
    private int loadOrderItems(OrderManager orders) throws IOException {
        int skipped = 0;
        File file = new File(folder, ORDER_ITEM_FILE);
        if (!file.exists()) {
            return 0;
        }
        BufferedReader in = new BufferedReader(new FileReader(file));
        try {
            String line = in.readLine();
            while (line != null) {
                if (!line.trim().isEmpty()) {
                    try {
                        String[] parts = line.split(SPLIT_PATTERN, -1);
                        if (parts.length != 5) {
                            throw new IllegalArgumentException("Wrong number of fields.");
                        }
                        Order order = orders.findById(Integer.parseInt(parts[0]));
                        if (order == null) {
                            throw new IllegalArgumentException("No order with that id.");
                        }
                        order.addItem(new OrderItem(Integer.parseInt(parts[1]), parts[2],
                                Double.parseDouble(parts[3]), Integer.parseInt(parts[4])));
                    } catch (IllegalArgumentException e) {
                        skipped++;
                    }
                }
                line = in.readLine();
            }
        } finally {
            in.close();
        }
        return skipped;
    }
}
