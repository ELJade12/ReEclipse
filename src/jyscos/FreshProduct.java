package jyscos;

/**
 * This is a fresh food product, such as bread, fruit or dairy. It has an expiry date.
 *
 * Student number: 21327332
 */
public class FreshProduct extends Product {

    private String expiryDate;

    /**
     * This creates a fresh product.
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

    /** @return the type name for a fresh product */
    @Override
    public String getType() {
        return Product.FRESH;
    }

    /** @return the expiry date */
    @Override
    public String getExtraDetail() {
        return expiryDate;
    }

    /** @return the expiry date as dd/mm/yyyy */
    public String getExpiryDate() {
        return expiryDate;
    }

    /**
     * This sets the expiry date.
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

    /** @return the normal product text with the expiry date on the end */
    @Override
    public String toString() {
        return super.toString() + " | Expires: " + expiryDate;
    }
}
