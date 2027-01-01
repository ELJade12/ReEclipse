package jyscos;

/**
 * This is a drink, such as juice or water. It has a volume in millilitres.
 *
 * Student number: 21327332
 */
public class DrinkProduct extends Product {

    private int volumeMl;

    /**
     * This creates a drink.
     *
     * @param id       unique id
     * @param name     product name
     * @param price    price in pounds
     * @param quantity number in stock
     * @param volumeMl volume of one bottle/can in millilitres (must be above 0)
     * @throws IllegalArgumentException if any value is invalid
     */
    public DrinkProduct(int id, String name, double price, int quantity, int volumeMl) {
        super(id, name, price, quantity);
        setVolumeMl(volumeMl);
    }

    /** @return the type name for a drink */
    @Override
    public String getType() {
        return Product.DRINK;
    }

    /** @return the volume in millilitres as text */
    @Override
    public String getExtraDetail() {
        return String.valueOf(volumeMl);
    }

    /** @return the volume in millilitres */
    public int getVolumeMl() {
        return volumeMl;
    }

    /**
     * This sets the volume.
     *
     * @param volumeMl the new volume in millilitres (must be above 0)
     * @throws IllegalArgumentException if the volume is not above 0
     */
    public void setVolumeMl(int volumeMl) {
        if (volumeMl <= 0) {
            throw new IllegalArgumentException("Volume must be greater than zero.");
        }
        this.volumeMl = volumeMl;
    }

    /** @return the normal product text with the volume on the end */
    @Override
    public String toString() {
        return super.toString() + " | Volume: " + volumeMl + " ml";
    }
}
