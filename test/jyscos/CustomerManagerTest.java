package jyscos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for CustomerManager: storing, finding and deleting customers, and
 * handing out ids.
 *
 * Student number: 21327332
 */
public class CustomerManagerTest {

    private CustomerManager manager;
    private Customer ann;
    private Customer bob;

    /** Each test starts with a fresh manager holding two customers. */
    @Before
    public void setUp() {
        manager = new CustomerManager();
        ann = new Customer(1, "Ann Lee", "ann@example.com", "07123456789");
        bob = new Customer(2, "Bob Ray", "bob@example.com", "07000000001");
        manager.addCustomer(ann);
        manager.addCustomer(bob);
    }

    @Test
    public void newManagerIsEmptyAndStartsAtIdOne() {
        CustomerManager empty = new CustomerManager();
        assertTrue(empty.isEmpty());
        assertEquals(1, empty.getNextId());
    }

    @Test
    public void addedCustomersCanBeFoundById() {
        assertSame(ann, manager.findById(1));
        assertSame(bob, manager.findById(2));
        assertFalse(manager.isEmpty());
    }

    @Test
    public void findingAnUnknownIdGivesNull() {
        assertNull(manager.findById(99));
    }

    @Test(expected = IllegalArgumentException.class)
    public void addingTheSameIdTwiceIsRejected() {
        manager.addCustomer(new Customer(1, "Someone Else", "x@example.com", "07999999999"));
    }

    @Test
    public void rejectedDuplicateLeavesTheOriginalCustomerInPlace() {
        try {
            manager.addCustomer(new Customer(1, "Someone Else", "x@example.com", "07999999999"));
        } catch (IllegalArgumentException expected) {
            // this is what should happen
        }
        assertSame(ann, manager.findById(1));
        assertEquals(2, manager.getAllCustomers().size());
    }

    @Test
    public void nextIdStaysAheadOfEveryIdUsed() {
        assertEquals(3, manager.getNextId());
        manager.addCustomer(new Customer(10, "Cat Day", "cat@example.com", "07111111111"));
        assertEquals(11, manager.getNextId());
        manager.addCustomer(new Customer(5, "Dan Fox", "dan@example.com", "07222222222"));
        assertEquals(11, manager.getNextId());
    }

    @Test
    public void deletingACustomerRemovesIt() {
        assertTrue(manager.deleteCustomer(1));
        assertNull(manager.findById(1));
        assertEquals(1, manager.getAllCustomers().size());
    }

    @Test
    public void deletingAnUnknownIdReturnsFalse() {
        assertFalse(manager.deleteCustomer(99));
        assertEquals(2, manager.getAllCustomers().size());
    }

    @Test
    public void changingTheReturnedListDoesNotChangeTheManager() {
        manager.getAllCustomers().clear();
        assertEquals(2, manager.getAllCustomers().size());
        assertSame(ann, manager.findById(1));
    }
}
