package jyscos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Unit tests for Customer and for the email and phone checks it relies on
 * (InputHelper.isValidEmail and InputHelper.isValidPhone).
 *
 * Student number: 21327332
 */
public class CustomerTest {

    @Test
    public void customerStoresItsValues() {
        Customer ann = new Customer(1, "Ann Lee", "ann@example.com", "07123456789");
        assertEquals(1, ann.getId());
        assertEquals("Ann Lee", ann.getName());
        assertEquals("ann@example.com", ann.getEmail());
        assertEquals("07123456789", ann.getPhone());
    }

    @Test
    public void nameIsTrimmed() {
        assertEquals("Ann Lee", new Customer(1, "  Ann Lee ", "ann@example.com", "07123456789").getName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void blankNameIsRejected() {
        new Customer(1, "  ", "ann@example.com", "07123456789");
    }

    @Test(expected = IllegalArgumentException.class)
    public void badEmailIsRejected() {
        new Customer(1, "Ann Lee", "ann-at-example.com", "07123456789");
    }

    @Test(expected = IllegalArgumentException.class)
    public void badPhoneIsRejected() {
        new Customer(1, "Ann Lee", "ann@example.com", "12ab");
    }

    @Test
    public void settersChangeTheValuesWhenTheyAreValid() {
        Customer ann = new Customer(1, "Ann Lee", "ann@example.com", "07123456789");
        ann.setName("Anne Lee");
        ann.setEmail("anne@example.com");
        ann.setPhone("+44 7123 456789");
        assertEquals("Anne Lee", ann.getName());
        assertEquals("anne@example.com", ann.getEmail());
        assertEquals("+44 7123 456789", ann.getPhone());
    }

    @Test
    public void aRejectedSetterLeavesTheOldValueInPlace() {
        Customer ann = new Customer(1, "Ann Lee", "ann@example.com", "07123456789");
        try {
            ann.setEmail("not an email");
        } catch (IllegalArgumentException expected) {
            // this is what should happen
        }
        assertEquals("ann@example.com", ann.getEmail());
    }

    @Test
    public void emailChecksAcceptGoodAddressesAndRejectBadOnes() {
        assertTrue(InputHelper.isValidEmail("a@b.co"));
        assertTrue(InputHelper.isValidEmail("first.last@shop.example.com"));
        assertFalse(InputHelper.isValidEmail(null));
        assertFalse(InputHelper.isValidEmail(""));
        assertFalse(InputHelper.isValidEmail("no-at-sign.com"));
        assertFalse(InputHelper.isValidEmail("two@@signs.com"));
        assertFalse(InputHelper.isValidEmail("@nothing-before.com"));
        assertFalse(InputHelper.isValidEmail("no@dot"));
        assertFalse(InputHelper.isValidEmail("dot@end."));
        assertFalse(InputHelper.isValidEmail("has space@x.com"));
    }

    @Test
    public void phoneChecksAcceptGoodNumbersAndRejectBadOnes() {
        assertTrue(InputHelper.isValidPhone("07123456789"));
        assertTrue(InputHelper.isValidPhone("+44 7123 456789"));
        assertTrue(InputHelper.isValidPhone("1234567"));          // shortest allowed: 7 digits
        assertTrue(InputHelper.isValidPhone("123456789012345"));  // longest allowed: 15 digits
        assertFalse(InputHelper.isValidPhone(null));
        assertFalse(InputHelper.isValidPhone("123456"));          // 6 digits: too short
        assertFalse(InputHelper.isValidPhone("1234567890123456")); // 16 digits: too long
        assertFalse(InputHelper.isValidPhone("07123-456789"));
        assertFalse(InputHelper.isValidPhone("abcdefghij"));
    }
}
