package jyscos;

/**
 * The parent class for everything Jyscos sells. It stores the details every
 * product has. Each kind of product (Fresh, Frozen, Drink) extends this class
 * and adds its own extra detail.
 * Fields are private and only changed through setters that check the new value.
 *
 * Student number: 21327332
 */
public abstract class Product {

    /** The names of the product types, shared so they are spelt the same everywhere. */
    public static final String FRESH = "Fresh";
    public static final String FROZEN = "Frozen";
    public static final String DRINK = "Drink";

    private int id;
    private String name;
    private double price;
    private int quantity;

    /**
     * Creates a new product.
     *
     * @param id       unique id for the product
     * @param name     product name (must not be empty)
     * @param price    price in pounds (must not be negative)
     * @param quantity number in stock (must not be negative)
     * @throws IllegalArgumentException if any value is invalid
     */
    public Product(int id, String name, double price, int quantity) {
        this.id = id;
        setName(name);
        setPrice(price);
        setQuantity(quantity);
    }

    /**
     * Each subclass says which type of product it is.
     *
     * @return the type name, e.g. "Fresh"
     */
    public abstract String getType();

    /**
     * Each subclass gives its own extra detail as text (the expiry date,
     * temperature or volume). This is used when saving to a file, so the file
     * code does not need to know which kind of product it has.
     *
     * @return the extra detail as text
     */
    public abstract String getExtraDetail();

    /** @return the product's unique id */
    public int getId() {
        return id;
    }

    /** @return the product's name */
    public String getName() {
        return name;
    }

    /** @return the price in pounds */
    public double getPrice() {
        return price;
    }

    /** @return the number in stock */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Sets the name.
     *
     * @param name the new name (must not be null or blank)
     * @throws IllegalArgumentException if the name is empty
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name.trim();
    }

    /**
     * Sets the price.
     *
     * @param price the new price (must not be negative)
     * @throws IllegalArgumentException if the price is negative
     */
    public void setPrice(double price) {
        if (Double.isNaN(price) || Double.isInfinite(price) || price < 0) {
            throw new IllegalArgumentException("Price must be a number and cannot be negative.");
        }
        this.price = price;
    }

    /**
     * Sets the quantity in stock.
     *
     * @param quantity the new quantity (must not be negative)
     * @throws IllegalArgumentException if the quantity is negative
     */
    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        this.quantity = quantity;
    }

    /** @return a readable one-line description of the product */
    @Override
    public String toString() {
        return String.format("ID: %d | %s | %s | Price: GBP %.2f | In stock: %d",
                id, getType(), name, price, quantity);
    }
}
