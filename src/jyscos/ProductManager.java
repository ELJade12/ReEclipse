package jyscos;

import java.util.ArrayList;

/**
 * This class stores the list of products. It does no printing or reading from the
 * console, so the GUI can reuse it and it can be tested on its own.
 *
 * Student number: 21327332
 */
public class ProductManager {

    private ArrayList<Product> products = new ArrayList<Product>();
    private int nextId = 1;

    /**
     * This gives the id that the next new product should use.
     *
     * @return the next free id
     */
    public int getNextId() {
        return nextId;
    }

    /**
     * This adds a product. The next free id is always kept ahead of every id used,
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
     * This finds a product by its id.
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
     * This replaces the product that has the same id as the one given. It is used when a
     * product is edited in the GUI.
     *
     * @param updated the new version of the product
     * @return true if a product was replaced, false if no product has that id
     */
    public boolean replaceProduct(Product updated) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId() == updated.getId()) {
                products.set(i, updated);
                return true;
            }
        }
        return false;
    }

    /**
     * This deletes the product with the given id.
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

    /** @return a new list of all the products (changing it does not change the manager) */
    public ArrayList<Product> getAllProducts() {
        return new ArrayList<Product>(products);
    }

    /**
     * This gets every product of one type.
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

    /**
     * This takes items out of stock, for example when they are added to an order.
     *
     * @param productId the id of the product
     * @param amount    how many to take (must be above 0 and no more than is in stock)
     * @return true if the stock was reduced, false if the product does not exist
     *         or there is not enough stock (nothing is changed in that case)
     */
    public boolean reduceStock(int productId, int amount) {
        Product product = findById(productId);
        if (product == null || amount <= 0 || amount > product.getQuantity()) {
            return false;
        }
        product.setQuantity(product.getQuantity() - amount);
        return true;
    }

    /**
     * This puts items back into stock, for example when an order is cancelled.
     *
     * @param productId the id of the product
     * @param amount    how many to put back (must be above 0)
     * @return true if the stock was increased, false if the product no longer exists
     */
    public boolean restoreStock(int productId, int amount) {
        Product product = findById(productId);
        if (product == null || amount <= 0) {
            return false;
        }
        product.setQuantity(product.getQuantity() + amount);
        return true;
    }

    /** @return true if there are no products */
    public boolean isEmpty() {
        return products.isEmpty();
    }
}
