package jyscos;

import java.util.ArrayList;

/**
 * Stores the list of products. This class does no printing or reading from the
 * console, so it can be reused by the GUI and tested on its own.
 *
 * Student number: 21327332
 */
public class ProductManager {

    private ArrayList<Product> products = new ArrayList<Product>();
    private int nextId = 1;

    /**
     * Gives the id the next new product should use.
     *
     * @return the next free id
     */
    public int getNextId() {
        return nextId;
    }

    /**
     * Adds a product. The next free id is kept ahead of every id used,
     * which also keeps things correct when products are loaded from a file.
     *
     * @param product the product to add
     * @throws IllegalArgumentException if a product with the same id already exists
     */
    public void addProduct(Product product) {
        if (findById(product.getId()) != null) {
            throw new IllegalArgumentException("A product with ID " + product.getId() + " already exists.");
        }
        products.add(product);
        if (product.getId() >= nextId) {
            nextId = product.getId() + 1;
        }
    }

    /**
     * Finds a product by its id.
     *
     * @param id the id to look for
     * @return the matching product, or null if there is none
     */
    public Product findById(int id) {
        for (Product p : products) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    /**
     * Deletes the product with the given id.
     *
     * @param id the id of the product to delete
     * @return true if a product was deleted, false if the id was not found
     */
    public boolean deleteProduct(int id) {
        Product product = findById(id);
        if (product == null) {
            return false;
        }
        products.remove(product);
        return true;
    }

    /** @return all the products */
    public ArrayList<Product> getAllProducts() {
        return products;
    }

    /**
     * Gets every product of one type.
     *
     * @param type the type name, e.g. Product.FRESH
     * @return a new list of the matching products
     */
    public ArrayList<Product> getProductsByType(String type) {
        ArrayList<Product> matches = new ArrayList<Product>();
        for (Product p : products) {
            if (p.getType().equals(type)) {
                matches.add(p);
            }
        }
        return matches;
    }

    /** @return true if there are no products */
    public boolean isEmpty() {
        return products.isEmpty();
    }
}
