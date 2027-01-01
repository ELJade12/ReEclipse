package jyscos;

import java.util.ArrayList;

/**
 * This class stores the list of customers. It does no printing or reading from the
 * console, so the GUI can reuse it and it can be tested on its own.
 *
 * Student number: 21327332
 */
public class CustomerManager {

    private ArrayList<Customer> customers = new ArrayList<Customer>();
    private int nextId = 1;

    /**
     * This gives the id that the next new customer should use.
     *
     * @return the next free id
     */
    public int getNextId() {
        return nextId;
    }

    /**
     * This adds a customer. The next free id is always kept ahead of every id used,
     * which also keeps things correct when customers are loaded from a file.
     *
     * @param customer the customer to add
     * @throws IllegalArgumentException if a customer with the same id already exists
     */
    public void addCustomer(Customer customer) {
        if (findById(customer.getId()) != null) {
            throw new IllegalArgumentException("A customer with ID " + customer.getId() + " already exists.");
        }
        customers.add(customer);
        if (customer.getId() >= nextId) {
            nextId = customer.getId() + 1;
        }
    }

    /**
     * This finds a customer by id.
     *
     * @param id the id to look for
     * @return the matching customer, or null if there is none
     */
    public Customer findById(int id) {
        for (Customer c : customers) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    /**
     * This deletes the customer with the given id.
     *
     * @param id the id of the customer to delete
     * @return true if a customer was deleted, false if the id was not found
     */
    public boolean deleteCustomer(int id) {
        Customer customer = findById(id);
        if (customer == null) {
            return false;
        }
        customers.remove(customer);
        return true;
    }

    /** @return a new list of all the customers (changing it does not change the manager) */
    public ArrayList<Customer> getAllCustomers() {
        return new ArrayList<Customer>(customers);
    }

    /** @return true if there are no customers */
    public boolean isEmpty() {
        return customers.isEmpty();
    }
}
