package jyscos;

/**
 * One line of an order: which product was bought, how many, and the price per
 * item at the time of the order. The product name and price are copied into the
 * line, so an old order still shows what was really sold even if the product is
 * later edited or deleted.
 *
 * Student number: 21327332
 */
public class OrderItem {

    private int productId;
    private String productName;
    private double unitPrice;
    private int quantity;

    /**
     * Creates an order line.
     *
     * @param productId   the id of the product bought
     * @param productName the product's name at the time of the order (must not be empty)
     * @param unitPrice   the price of one item in pounds (must not be negative)
     * @param quantity    how many were bought (must be above 0)
     * @throws IllegalArgumentException if any value is invalid
     */
    public OrderItem(int productId, String productName, double unitPrice, int quantity) {
        this.productId = productId;
        if (productName == null || productName.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }
        this.productName = productName.trim();
        if (Double.isNaN(unitPrice) || Double.isInfinite(unitPrice) || unitPrice < 0) {
            throw new IllegalArgumentException("Price must be a number and cannot be negative.");
        }
        this.unitPrice = unitPrice;
        setQuantity(quantity);
    }

    /** @return the id of the product bought */
    public int getProductId() {
        return productId;
    }

    /** @return the product's name at the time of the order */
    public String getProductName() {
        return productName;
    }

    /** @return the price of one item in pounds */
    public double getUnitPrice() {
        return unitPrice;
    }

    /** @return how many were bought */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Sets how many were bought.
     *
     * @param quantity the new quantity (must be above 0)
     * @throws IllegalArgumentException if the quantity is not above 0
     */
    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        this.quantity = quantity;
    }

    /** @return the cost of this line: price per item times quantity */
    public double getTotal() {
        return unitPrice * quantity;
    }

    /** @return a readable one-line description of this line */
    @Override
    public String toString() {
        return String.format("Product ID %d | %s | %d x GBP %.2f = GBP %.2f",
                productId, productName, quantity, unitPrice, getTotal());
    }
}
