package jyscos;

/**
 * A fresh food product, such as bread, fruit or dairy. It has an expiry date.
 *
 * Student number: 21327332
 */
public class FreshProduct extends Product {

    private String expiryDate;

    /**
     * Creates a fresh product.
     *
     * @param id         unique id
     * @param name       product name
     * @param price      price in pounds
     * @param quantity   number in stock
     * @param expiryDate expiry date as dd/mm/yyyy
     * @throws IllegalArgumentException if any value is invalid
     */
    public FreshProduct(int id, String name, double price, int quantity, String expiryDate) {
        super(id, name, price, quantity);
        setExpiryDate(expiryDate);
    }

    @Override
    public String getType() {
        return Product.FRESH;
    }

    @Override
    public String getExtraDetail() {
        return expiryDate;
    }

    /** @return the expiry date as dd/mm/yyyy */
    public String getExpiryDate() {
        return expiryDate;
    }

    /**
     * Sets the expiry date.
     *
     * @param expiryDate the new date as dd/mm/yyyy
     * @throws IllegalArgumentException if the date is not valid
     */
    public void setExpiryDate(String expiryDate) {
        if (!InputHelper.isValidDate(expiryDate)) {
            throw new IllegalArgumentException("Expiry date must be a valid date as dd/mm/yyyy.");
        }
        this.expiryDate = expiryDate;
    }

    @Override
    public String toString() {
        return super.toString() + " | Expires: " + expiryDate;
    }
}
