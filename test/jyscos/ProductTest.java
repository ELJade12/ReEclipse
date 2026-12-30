package jyscos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Unit tests for Product and its subclasses (FreshProduct, FrozenProduct and
 * DrinkProduct): that valid values are stored, that invalid values are rejected,
 * and that each subclass behaves correctly through the Product type.
 *
 * Student number: 21327332
 */
public class ProductTest {

    // ---------- FreshProduct ----------

    @Test
    public void freshProductStoresItsValues() {
        FreshProduct bread = new FreshProduct(1, "Bread", 1.20, 10, "01/02/2027");
        assertEquals(1, bread.getId());
        assertEquals("Bread", bread.getName());
        assertEquals(1.20, bread.getPrice(), 0.0001);
        assertEquals(10, bread.getQuantity());
        assertEquals("01/02/2027", bread.getExpiryDate());
        assertEquals(Product.FRESH, bread.getType());
    }

    @Test
    public void nameIsTrimmed() {
        Product bread = new FreshProduct(1, "  Bread  ", 1.20, 10, "01/02/2027");
        assertEquals("Bread", bread.getName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void blankNameIsRejected() {
        new FreshProduct(1, "   ", 1.20, 10, "01/02/2027");
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativePriceIsRejected() {
        new FreshProduct(1, "Bread", -0.01, 10, "01/02/2027");
    }

    @Test
    public void zeroPriceIsAllowed() {
        Product free = new FreshProduct(1, "Sample", 0, 10, "01/02/2027");
        assertEquals(0, free.getPrice(), 0.0001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void notANumberPriceIsRejected() {
        new FreshProduct(1, "Bread", Double.NaN, 10, "01/02/2027");
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativeQuantityIsRejected() {
        new FreshProduct(1, "Bread", 1.20, -1, "01/02/2027");
    }

    @Test(expected = IllegalArgumentException.class)
    public void impossibleExpiryDateIsRejected() {
        new FreshProduct(1, "Bread", 1.20, 10, "31/02/2027");
    }

    @Test(expected = IllegalArgumentException.class)
    public void wrongDateFormatIsRejected() {
        new FreshProduct(1, "Bread", 1.20, 10, "2027-02-01");
    }

    // ---------- FrozenProduct ----------

    @Test
    public void frozenProductAcceptsTheEdgesOfItsTemperatureRange() {
        assertEquals(-50, new FrozenProduct(1, "Peas", 2.5, 5, -50).getStorageTemperature(), 0.0001);
        assertEquals(0, new FrozenProduct(2, "Ice", 1.0, 5, 0).getStorageTemperature(), 0.0001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void frozenProductRejectsATemperatureAboveZero() {
        new FrozenProduct(1, "Peas", 2.5, 5, 0.5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void frozenProductRejectsATemperatureBelowMinusFifty() {
        new FrozenProduct(1, "Peas", 2.5, 5, -50.5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void frozenProductRejectsNotANumberTemperature() {
        new FrozenProduct(1, "Peas", 2.5, 5, Double.NaN);
    }

    // ---------- DrinkProduct ----------

    @Test
    public void drinkProductStoresItsVolume() {
        DrinkProduct cola = new DrinkProduct(3, "Cola", 0.99, 20, 330);
        assertEquals(330, cola.getVolumeMl());
        assertEquals(Product.DRINK, cola.getType());
    }

    @Test(expected = IllegalArgumentException.class)
    public void drinkProductRejectsZeroVolume() {
        new DrinkProduct(3, "Cola", 0.99, 20, 0);
    }

    // ---------- polymorphism ----------

    @Test
    public void eachSubclassGivesItsOwnTypeAndExtraDetailThroughProduct() {
        Product[] products = {
            new FreshProduct(1, "Bread", 1.20, 10, "01/02/2027"),
            new FrozenProduct(2, "Peas", 2.5, 5, -18.5),
            new DrinkProduct(3, "Cola", 0.99, 20, 330)
        };
        assertEquals("Fresh", products[0].getType());
        assertEquals("Frozen", products[1].getType());
        assertEquals("Drink", products[2].getType());
        assertEquals("01/02/2027", products[0].getExtraDetail());
        assertEquals("-18.5", products[1].getExtraDetail());
        assertEquals("330", products[2].getExtraDetail());
    }

    @Test
    public void toStringShowsTheTypeNameAndPrice() {
        String text = new DrinkProduct(3, "Cola", 0.99, 20, 330).toString();
        assertTrue(text.contains("Drink"));
        assertTrue(text.contains("Cola"));
        assertTrue(text.contains("GBP 0.99"));
    }
}
