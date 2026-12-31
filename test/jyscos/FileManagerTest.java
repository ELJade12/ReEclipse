package jyscos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Unit tests for FileManager: that saving and loading gives back the same
 * records, and that damaged or missing files are handled safely. Each test
 * uses its own temporary folder, so the real data folder is never touched.
 *
 * Student number: 21327332
 */
public class FileManagerTest {

    @Rule
    public TemporaryFolder temp = new TemporaryFolder();

    private String folder;
    private FileManager files;

    private ProductManager products;
    private CustomerManager customers;
    private OrderManager orders;

    @Before
    public void setUp() {
        folder = temp.getRoot().getPath();
        files = new FileManager(folder);
        products = new ProductManager();
        customers = new CustomerManager();
        orders = new OrderManager();
    }

    /** Adds one product of each type, two customers and one order with two lines. */
    private void fillWithSampleData() {
        products.addProduct(new FreshProduct(1, "Bread", 1.20, 6, "01/02/2027"));
        products.addProduct(new FrozenProduct(2, "Peas", 2.50, 7, -18.5));
        products.addProduct(new DrinkProduct(3, "Cola", 0.99, 18, 330));
        customers.addCustomer(new Customer(1, "Ann Lee", "ann@example.com", "07123456789"));
        customers.addCustomer(new Customer(2, "Bob Ray", "bob@example.com", "+44 7000 000001"));
        Order order = new Order(1, 1, "Ann Lee", "30/12/2026");
        order.addItem(new OrderItem(1, "Bread", 1.20, 4));
        order.addItem(new OrderItem(3, "Cola", 0.99, 2));
        orders.addOrder(order);
    }

    private void writeFile(String name, String... lines) throws IOException {
        Files.write(new File(folder, name).toPath(), Arrays.asList(lines), StandardCharsets.UTF_8);
    }

    /** Loads into brand new managers, so the result only holds what came from the files. */
    private int reload(ProductManager p, CustomerManager c, OrderManager o) throws IOException {
        return files.loadAll(p, c, o);
    }

    // ---------- the constructor ----------

    @Test(expected = IllegalArgumentException.class)
    public void aBlankFolderNameIsRejected() {
        new FileManager("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void aMissingFolderNameIsRejected() {
        new FileManager(null);
    }

    @Test
    public void theFolderNameIsKept() {
        assertEquals(folder, files.getFolder());
    }

    // ---------- nothing saved yet ----------

    @Test
    public void loadingWhenNoFilesExistGivesEmptyManagersAndNothingSkipped() throws IOException {
        int skipped = reload(products, customers, orders);
        assertEquals(0, skipped);
        assertTrue(products.isEmpty());
        assertTrue(customers.isEmpty());
        assertTrue(orders.isEmpty());
    }

    // ---------- saving then loading ----------

    @Test
    public void productsOfEveryTypeSurviveSavingAndLoading() throws IOException {
        fillWithSampleData();
        files.saveAll(products, customers, orders);

        ProductManager p = new ProductManager();
        assertEquals(0, reload(p, new CustomerManager(), new OrderManager()));
        assertEquals(3, p.getAllProducts().size());

        Product bread = p.findById(1);
        assertTrue(bread instanceof FreshProduct);
        assertEquals("Bread", bread.getName());
        assertEquals(1.20, bread.getPrice(), 0.0001);
        assertEquals(6, bread.getQuantity());
        assertEquals("01/02/2027", ((FreshProduct) bread).getExpiryDate());

        Product peas = p.findById(2);
        assertTrue(peas instanceof FrozenProduct);
        assertEquals(7, peas.getQuantity());
        assertEquals(-18.5, ((FrozenProduct) peas).getStorageTemperature(), 0.0001);

        Product cola = p.findById(3);
        assertTrue(cola instanceof DrinkProduct);
        assertEquals(18, cola.getQuantity());
        assertEquals(330, ((DrinkProduct) cola).getVolumeMl());
    }

    @Test
    public void customersSurviveSavingAndLoading() throws IOException {
        fillWithSampleData();
        files.saveAll(products, customers, orders);

        CustomerManager c = new CustomerManager();
        reload(new ProductManager(), c, new OrderManager());
        assertEquals(2, c.getAllCustomers().size());
        assertEquals("Ann Lee", c.findById(1).getName());
        assertEquals("ann@example.com", c.findById(1).getEmail());
        assertEquals("+44 7000 000001", c.findById(2).getPhone());
    }

    @Test
    public void ordersAndTheirLinesSurviveSavingAndLoading() throws IOException {
        fillWithSampleData();
        files.saveAll(products, customers, orders);

        OrderManager o = new OrderManager();
        assertEquals(0, reload(new ProductManager(), new CustomerManager(), o));
        Order order = o.findById(1);
        assertNotNull(order);
        assertEquals(1, order.getCustomerId());
        assertEquals("Ann Lee", order.getCustomerName());
        assertEquals("30/12/2026", order.getDate());
        assertEquals(2, order.getItems().size());
        assertEquals(4, order.findItem(1).getQuantity());
        assertEquals(2, order.findItem(3).getQuantity());
        assertEquals(6.78, order.getTotal(), 0.0001);
    }

    @Test
    public void loadingDoesNotChangeTheStockThatWasSaved() throws IOException {
        fillWithSampleData();
        files.saveAll(products, customers, orders);

        ProductManager p = new ProductManager();
        reload(p, new CustomerManager(), new OrderManager());
        assertEquals(6, p.findById(1).getQuantity());
        assertEquals(18, p.findById(3).getQuantity());
    }

    @Test
    public void newIdsContinueAfterTheHighestLoadedId() throws IOException {
        fillWithSampleData();
        files.saveAll(products, customers, orders);

        ProductManager p = new ProductManager();
        CustomerManager c = new CustomerManager();
        OrderManager o = new OrderManager();
        reload(p, c, o);
        assertEquals(4, p.getNextId());
        assertEquals(3, c.getNextId());
        assertEquals(2, o.getNextId());
    }

    @Test
    public void savingEmptyManagersAndLoadingGivesEmptyManagers() throws IOException {
        files.saveAll(products, customers, orders);
        ProductManager p = new ProductManager();
        assertEquals(0, reload(p, new CustomerManager(), new OrderManager()));
        assertTrue(p.isEmpty());
    }

    @Test
    public void savingCreatesTheFolderIfItDoesNotExist() throws IOException {
        String newFolder = new File(folder, "made/for/this").getPath();
        FileManager other = new FileManager(newFolder);
        fillWithSampleData();
        other.saveAll(products, customers, orders);
        assertTrue(new File(newFolder, "products.txt").exists());
        assertTrue(new File(newFolder, "customers.txt").exists());
        assertTrue(new File(newFolder, "orders.txt").exists());
        assertTrue(new File(newFolder, "orderitems.txt").exists());
    }

    @Test
    public void aSecondSaveReplacesTheFirst() throws IOException {
        fillWithSampleData();
        files.saveAll(products, customers, orders);
        products.deleteProduct(2);
        files.saveAll(products, customers, orders);

        ProductManager p = new ProductManager();
        reload(p, new CustomerManager(), new OrderManager());
        assertEquals(2, p.getAllProducts().size());
        assertNull(p.findById(2));
    }

    @Test
    public void theSeparatorCharacterInANameIsSavedAsASlashSoTheFileStaysReadable() throws IOException {
        products.addProduct(new FreshProduct(1, "Bread | loaf", 1.20, 6, "01/02/2027"));
        files.saveAll(products, customers, orders);

        ProductManager p = new ProductManager();
        assertEquals(0, reload(p, new CustomerManager(), new OrderManager()));
        assertEquals("Bread / loaf", p.findById(1).getName());
    }

    // ---------- damaged files ----------

    @Test
    public void damagedProductLinesAreSkippedAndCounted() throws IOException {
        writeFile("products.txt",
                "Fresh|1|Bread|1.2|6|01/02/2027",       // good
                "junk",                                  // wrong number of fields
                "Fresh|9|Milk|abc|3|01/01/2027",         // price is not a number
                "Frozen|8|Ice|1.0|1|5",                  // temperature out of range
                "Mystery|7|Thing|1.0|1|x",               // unknown type
                "Fresh|6|Eggs|1.0|-4|01/01/2027",        // negative stock
                "");                                     // blank lines are ignored, not counted
        ProductManager p = new ProductManager();
        int skipped = reload(p, new CustomerManager(), new OrderManager());
        assertEquals(5, skipped);
        assertEquals(1, p.getAllProducts().size());
        assertNotNull(p.findById(1));
    }

    @Test
    public void aRepeatedIdInTheFileIsSkippedAndTheFirstOneIsKept() throws IOException {
        writeFile("products.txt",
                "Fresh|1|Bread|1.2|6|01/02/2027",
                "Fresh|1|Other|9.9|1|01/02/2027");
        ProductManager p = new ProductManager();
        assertEquals(1, reload(p, new CustomerManager(), new OrderManager()));
        assertEquals("Bread", p.findById(1).getName());
    }

    @Test
    public void damagedCustomerLinesAreSkippedAndCounted() throws IOException {
        writeFile("customers.txt",
                "1|Ann Lee|ann@example.com|07123456789",
                "2|Bob Ray|not-an-email|07000000001",
                "x|Cat Day|cat@example.com|07111111111",
                "3|Dan");
        CustomerManager c = new CustomerManager();
        int skipped = reload(new ProductManager(), c, new OrderManager());
        assertEquals(3, skipped);
        assertEquals(1, c.getAllCustomers().size());
    }

    @Test
    public void damagedOrderLinesAreSkippedAndCounted() throws IOException {
        writeFile("orders.txt",
                "1|1|Ann Lee|30/12/2026",
                "2|1|Ann Lee|31/02/2026",
                "3|1||30/12/2026",
                "four|1|Ann Lee|30/12/2026");
        OrderManager o = new OrderManager();
        int skipped = reload(new ProductManager(), new CustomerManager(), o);
        assertEquals(3, skipped);
        assertEquals(1, o.getAllOrders().size());
    }

    @Test
    public void anOrderLineForAnOrderThatIsNotInTheFileIsSkipped() throws IOException {
        writeFile("orders.txt", "1|1|Ann Lee|30/12/2026");
        writeFile("orderitems.txt",
                "1|3|Cola|0.99|2",
                "99|3|Cola|0.99|2",       // no order 99
                "1|3|Cola|0.99|0",        // quantity must be above zero
                "1|3|Cola|free|2");       // price is not a number
        OrderManager o = new OrderManager();
        int skipped = reload(new ProductManager(), new CustomerManager(), o);
        assertEquals(3, skipped);
        assertEquals(1, o.findById(1).getItems().size());
    }
}
