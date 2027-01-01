package jyscos;

/**
 * This is a frozen food product, such as peas or ice cream. It has a storage temperature.
 *
 * Student number: 21327332
 */
public class FrozenProduct extends Product {

    private double storageTemperature;

    /**
     * This creates a frozen product.
     *
     * @param id                 unique id
     * @param name               product name
     * @param price              price in pounds
     * @param quantity           number in stock
     * @param storageTemperature the temperature to store it at, in Celsius (0 or below)
     * @throws IllegalArgumentException if any value is invalid
     */
    public FrozenProduct(int id, String name, double price, int quantity, double storageTemperature) {
        super(id, name, price, quantity);
        setStorageTemperature(storageTemperature);
    }

    /** @return the type name for a frozen product */
    @Override
    public String getType() {
        return Product.FROZEN;
    }

    /** @return the storage temperature as text */
    @Override
    public String getExtraDetail() {
        return String.valueOf(storageTemperature);
    }

    /** @return the storage temperature in Celsius */
    public double getStorageTemperature() {
        return storageTemperature;
    }

    /**
     * This sets the storage temperature.
     *
     * @param storageTemperature the new temperature in Celsius (between -50 and 0)
     * @throws IllegalArgumentException if the temperature is not a freezing temperature
     */
    public void setStorageTemperature(double storageTemperature) {
        if (Double.isNaN(storageTemperature) || storageTemperature > 0 || storageTemperature < -50) {
            throw new IllegalArgumentException("Frozen food must be stored between -50 and 0 degrees C.");
        }
        this.storageTemperature = storageTemperature;
    }

    /** @return the normal product text with the storage temperature on the end */
    @Override
    public String toString() {
        return super.toString() + " | Store at: " + storageTemperature + " C";
    }
}
