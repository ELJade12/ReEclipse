package jyscos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for ProductManager: storing, finding, replacing and deleting
 * products, handing out ids, and reducing and restoring stock.
 *
 * Student number: 21327332
 */
public class ProductManagerTest {

    private ProductManager manager;
    private Product bread;
    private Product peas;

    /** Each test starts with a fresh manager holding two products. */
    @Before
    public void setUp() {
        manager = new ProductManager();
        bread = new FreshProduct(1, "Bread", 1.20, 10, "01/02/2027");
        peas = new FrozenProduct(2, "Peas", 2.50, 5, -18);
        manager.addProduct(bread);
        manager.addProduct(peas);
    }

    @Test
    public void newManagerIsEmptyAndStartsAtIdOne() {
        ProductManager empty = new ProductManager();
        assertTrue(empty.isEmpty());
        assertEquals(1, empty.getNextId());
    }

    @Test
    public void addedProductsCanBeFoundById() {
        assertSame(bread, manager.findById(1));
        assertSame(peas, manager.findById(2));
        assertFalse(manager.isEmpty());
    }

    @Test
    public void findingAnUnknownIdGivesNull() {
        assertNull(manager.findById(99));
    }

    @Test(expected = IllegalArgumentException.class)
    public void addingTheSameIdTwiceIsRejected() {
        manager.addProduct(new DrinkProduct(1, "Cola", 0.99, 20, 330));
    }

    @Test
    public void nextIdStaysAheadOfEveryIdUsed() {
        assertEquals(3, manager.getNextId());
        // e.g. a product loaded from a file with a high id
        manager.addProduct(new DrinkProduct(10, "Cola", 0.99, 20, 330));
        assertEquals(11, manager.getNextId());
        // adding a lower id later does not move it back
        manager.addProduct(new DrinkProduct(5, "Juice", 1.50, 20, 1000));
        assertEquals(11, manager.getNextId());
    }

    @Test
    public void deletingAProductRemovesIt() {
        assertTrue(manager.deleteProduct(1));
        assertNull(manager.findById(1));
        assertEquals(1, manager.getAllProducts().size());
    }

    @Test
    public void deletingAnUnknownIdReturnsFalse() {
        assertFalse(manager.deleteProduct(99));
        assertEquals(2, manager.getAllProducts().size());
    }

    @Test
    public void productsCanBeListedByType() {
        manager.addProduct(new FreshProduct(3, "Milk", 1.00, 8, "05/01/2027"));
        assertEquals(2, manager.getProductsByType(Product.FRESH).size());
        assertEquals(1, manager.getProductsByType(Product.FROZEN).size());
        assertEquals(0, manager.getProductsByType(Product.DRINK).size());
    }

    @Test
    public void replacingAProductSwapsItForTheNewVersion() {
        Product newBread = new FreshProduct(1, "Brown Bread", 1.50, 4, "03/02/2027");
        assertTrue(manager.replaceProduct(newBread));
        assertSame(newBread, manager.findById(1));
        assertEquals(2, manager.getAllProducts().size());
    }

    @Test
    public void replacingAnUnknownIdReturnsFalse() {
        assertFalse(manager.replaceProduct(new DrinkProduct(99, "Cola", 0.99, 20, 330)));
    }

    // ---------- stock ----------

    @Test
    public void reducingStockTakesTheAmountOff() {
        assertTrue(manager.reduceStock(1, 4));
        assertEquals(6, bread.getQuantity());
    }

    @Test
    public void reducingStockByExactlyWhatIsLeftGivesZero() {
        assertTrue(manager.reduceStock(1, 10));
        assertEquals(0, bread.getQuantity());
    }

    @Test
    public void reducingStockByMoreThanIsLeftFailsAndChangesNothing() {
        assertFalse(manager.reduceStock(1, 11));
        assertEquals(10, bread.getQuantity());
    }

    @Test
    public void reducingStockByZeroOrLessFailsAndChangesNothing() {
        assertFalse(manager.reduceStock(1, 0));
        assertFalse(manager.reduceStock(1, -3));
        assertEquals(10, bread.getQuantity());
    }

    @Test
    public void reducingStockOfAnUnknownProductFails() {
        assertFalse(manager.reduceStock(99, 1));
    }

    @Test
    public void restoringStockPutsTheAmountBack() {
        manager.reduceStock(1, 4);
        assertTrue(manager.restoreStock(1, 4));
        assertEquals(10, bread.getQuantity());
    }

    @Test
    public void restoringStockRejectsBadAmountsAndUnknownProducts() {
        assertFalse(manager.restoreStock(1, 0));
        assertFalse(manager.restoreStock(1, -2));
        assertFalse(manager.restoreStock(99, 1));
        assertEquals(10, bread.getQuantity());
    }

    @Test
    public void changingTheReturnedListDoesNotChangeTheManager() {
        manager.getAllProducts().clear();
        assertEquals(2, manager.getAllProducts().size());
    }
}
